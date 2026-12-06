package pl.edu.agh.to.clinic.doctor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.edu.agh.to.clinic.doctor.dtos.CreateDoctorRequest;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorDetailsResponse;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DoctorController.class)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    @Test
    void shouldReturnAllDoctorsWhenPwzIsNotProvided() throws Exception {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "4301371", "Surgeon");
        when(doctorService.getDoctors()).thenReturn(List.of(doctor));

        mockMvc.perform(get("/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$[0].lastName").value("Bupop"))
                .andExpect(jsonPath("$[0].pwz").value("4301371"));

        // kontroler powinien wejść do gałęzi else bez filtrowania po PWZ
        verify(doctorService).getDoctors();
        verify(doctorService, never()).getDoctorByPwz(any());
    }

    @Test
    void shouldReturnFilteredDoctorWhenPwzIsProvided() throws Exception {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "4301371", "Surgeon");
        when(doctorService.getDoctorByPwz("4301371")).thenReturn(Optional.of(doctor));

        mockMvc.perform(get("/doctors").param("pwz", "4301371"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].pwz").value("4301371"));

        // kontroler mapuje Optional<Doctor> na jednoelementową listę i nie pobiera wszystkich lekarzy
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
        DoctorDetailsResponse details = new DoctorDetailsResponse(1, "Arkadiusz", "Bupop", "4301371", "Surgeon");
        when(doctorService.getDoctorDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/doctors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.lastName").value("Bupop"))
                .andExpect(jsonPath("$.pwz").value("4301371"))
                .andExpect(jsonPath("$.specialization").value("Surgeon"));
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
        Doctor saved = new Doctor("Arkadiusz", "Bupop", "4301371", "Surgeon");
        when(doctorService.createDoctor(any(CreateDoctorRequest.class))).thenReturn(saved);

        String validJson = """
                {
                    "firstName": "Arkadiusz",
                    "lastName": "Bupop",
                    "pwz": "4301371",
                    "specialization": "Surgeon"
                }
                """;

        mockMvc.perform(post("/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.pwz").value("4301371"))
                .andExpect(jsonPath("$.specialization").value("Surgeon"));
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