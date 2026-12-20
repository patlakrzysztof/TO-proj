package pl.edu.agh.to.clinic.doctor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.edu.agh.to.clinic.doctor.dtos.CreateDoctorRequest;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorDetailsResponse;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorResponse;
import pl.edu.agh.to.clinic.office.dtos.OfficeResponse;
import pl.edu.agh.to.clinic.shift.dtos.DoctorShiftResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static pl.edu.agh.to.clinic.doctor.Specialization.SURGEON;

@WebMvcTest(DoctorController.class)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    @Test
    void shouldReturnAllDoctorsWhenPwzIsNotProvided() throws Exception {
        DoctorResponse doctorResponse = new DoctorResponse(1, "Arkadiusz", "Bupop", SURGEON);
        when(doctorService.getDoctors()).thenReturn(List.of(doctorResponse));

        mockMvc.perform(get("/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$[0].lastName").value("Bupop"))
                .andExpect(jsonPath("$[0].specialization").value("SURGEON"));

        // kontroler powinien wejść do gałęzi else bez filtrowania po PWZ
        verify(doctorService).getDoctors();
        verify(doctorService, never()).getDoctorByPwz(any());
    }

    @Test
    void shouldReturnFilteredDoctorWhenPwzIsProvided() throws Exception {
        DoctorResponse doctorResponse = new DoctorResponse(1, "Arkadiusz", "Bupop", SURGEON);
        when(doctorService.getDoctorByPwz("4301371")).thenReturn(Optional.of(doctorResponse));

        mockMvc.perform(get("/doctors").param("pwz", "4301371"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$[0].lastName").value("Bupop"))
                .andExpect(jsonPath("$[0].specialization").value("SURGEON"));

        verify(doctorService).getDoctorByPwz("4301371");
        verify(doctorService, never()).getDoctors();
    }

    @Test
    void shouldReturnEmptyListWhenDoctorWithGivenPwzDoesNotExist() throws Exception {
        when(doctorService.getDoctorByPwz("1211113")).thenReturn(Optional.empty());

        // brak lekarza o podanym PWZ zwraca 200 OK z pustą listą [] zamiast 404
        mockMvc.perform(get("/doctors").param("pwz", "1211113"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void shouldReturn200WhenDoctorDetailsAreFound() throws Exception {
        DoctorDetailsResponse details = new DoctorDetailsResponse(1, "Arkadiusz", "Bupop", "4301371", SURGEON, List.of());
        when(doctorService.getDoctorDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/doctors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.lastName").value("Bupop"))
                .andExpect(jsonPath("$.pwz").value("4301371"))
                .andExpect(jsonPath("$.specialization").value("SURGEON"));
    }

    @Test
    void shouldReturn200WhenDoctorDetailsAreFoundWithoutShift() throws Exception {
        DoctorDetailsResponse details = new DoctorDetailsResponse(
                1, "Arkadiusz", "Bupop", "4301371", SURGEON, List.of()
        );
        when(doctorService.getDoctorDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/doctors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.lastName").value("Bupop"))
                .andExpect(jsonPath("$.pwz").value("4301371"))
                .andExpect(jsonPath("$.specialization").value("SURGEON"))
                .andExpect(jsonPath("$.shifts").isArray())
                .andExpect(jsonPath("$.shifts").isEmpty());
    }

    @Test
    void shouldReturn200WhenDoctorDetailsAreFoundWithShift() throws Exception {
        OfficeResponse office = new OfficeResponse(2, "101");
        DoctorShiftResponse shift = new DoctorShiftResponse(
                1,
                office,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        );
        DoctorDetailsResponse details = new DoctorDetailsResponse(
                1, "Arkadiusz", "Bupop", "4301371", SURGEON, List.of(shift)
        );
        when(doctorService.getDoctorDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/doctors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.lastName").value("Bupop"))
                .andExpect(jsonPath("$.pwz").value("4301371"))
                .andExpect(jsonPath("$.specialization").value("SURGEON"))
                .andExpect(jsonPath("$.shifts").isArray())
                .andExpect(jsonPath("$.shifts.length()").value(1))
                .andExpect(jsonPath("$.shifts[0].id").value(1))
                .andExpect(jsonPath("$.shifts[0].office.id").value(2))
                .andExpect(jsonPath("$.shifts[0].office.number").value("101")) // sprawdź nazwę pola w OfficeResponse
                .andExpect(jsonPath("$.shifts[0].date").value("2026-12-19"))
                .andExpect(jsonPath("$.shifts[0].startTime").value("08:00:00"))
                .andExpect(jsonPath("$.shifts[0].endTime").value("12:00:00"));
    }

    @Test
    void shouldReturn404WhenDoctorDetailsNotFound() throws Exception {
        when(doctorService.getDoctorDetails(99)).thenReturn(Optional.empty());

        // kontroler rzuca ResponseStatusException(HttpStatus.NOT_FOUND) dla pustego Optionala
        mockMvc.perform(get("/doctors/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateDoctorAndReturn201WhenRequestIsValid() throws Exception {
        DoctorResponse doctorResponse = new DoctorResponse(1, "Arkadiusz", "Bupop", Specialization.SURGEON);
        when(doctorService.createDoctor(any(CreateDoctorRequest.class))).thenReturn(doctorResponse);

        String validJson = """
                {
                    "firstName": "Arkadiusz",
                    "lastName": "Bupop",
                    "pwz": "4301371",
                    "specialization": "SURGEON"
                }
                """;

        mockMvc.perform(post("/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.lastName").value("Bupop"))
                .andExpect(jsonPath("$.specialization").value("SURGEON"));
    }

    @Test
    void shouldReturn400WhenRequestPayloadIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "firstName": "",
                    "lastName": "Bupop",
                    "pwz": "0301371",
                    "specialization": "Surgeon"
                }
                """;

        mockMvc.perform(post("/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(doctorService, never()).createDoctor(any());
    }

    @Test
    void shouldDeleteDoctorAndReturn204() throws Exception {
        mockMvc.perform(delete("/doctors/1"))
                .andExpect(status().isNoContent());

        verify(doctorService).deleteDoctor(1);
    }
}