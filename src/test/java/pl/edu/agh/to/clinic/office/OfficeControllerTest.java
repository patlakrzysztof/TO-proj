package pl.edu.agh.to.clinic.office;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.edu.agh.to.clinic.doctor.Specialization;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorResponse;
import pl.edu.agh.to.clinic.office.dtos.CreateOfficeRequest;
import pl.edu.agh.to.clinic.office.dtos.OfficeDetailsResponse;
import pl.edu.agh.to.clinic.office.dtos.OfficeResponse;
import pl.edu.agh.to.clinic.shift.dtos.OfficeShiftResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OfficeController.class)
class OfficeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OfficeService officeService;

    @Test
    void shouldReturnAllOfficesWhenNumberIsNotProvided() throws Exception {
        OfficeResponse officeResponse = new OfficeResponse(1, "0-1");
        when(officeService.getOffices()).thenReturn(List.of(officeResponse));

        mockMvc.perform(get("/offices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].number").value("0-1"));

        // trzeba sie upewnic ze kontroler wszed do galezi else (bez filtrowania po numerze)
        verify(officeService).getOffices();
        verify(officeService, never()).getOfficeByNumber(any());
    }

    @Test
    void shouldReturnFilteredOfficeWhenNumberIsProvided() throws Exception {
        OfficeResponse officeResponse = new OfficeResponse(1, "0-1");
        when(officeService.getOfficeByNumber("0-1")).thenReturn(Optional.of(officeResponse));

        mockMvc.perform(get("/offices").param("number", "0-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].number").value("0-1"));

        // Kontroler powinien zamienić Optional na listę jednoelementową i nie pobierać wszystkich gabinetów
        verify(officeService).getOfficeByNumber("0-1");
        verify(officeService, never()).getOffices();
    }

    @Test
    void shouldReturnEmptyListWhenOfficeWithGivenNumberDoesNotExist() throws Exception {
        when(officeService.getOfficeByNumber("9-9")).thenReturn(Optional.empty());

        // brak pasującego gabinetu zwraca 200 OK z pustą listą [] zamiast 404
        mockMvc.perform(get("/offices").param("number", "9-9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void shouldReturn200WhenOfficeDetailsAreFoundWithoutShift() throws Exception {
        OfficeDetailsResponse details = new OfficeDetailsResponse(1, "0-1", List.of());
        when(officeService.getOfficeDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/offices/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.number").value("0-1"))
                .andExpect(jsonPath("$.shifts").isArray())
                .andExpect(jsonPath("$.shifts").isEmpty());
    }

    @Test
    void shouldReturn200WhenOfficeDetailsAreFoundWithShift() throws Exception {
        DoctorResponse doctor = new DoctorResponse(10, "Arkadiusz", "Bupop", Specialization.SURGEON);
        OfficeShiftResponse shift = new OfficeShiftResponse(
                100,
                doctor,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        );
        OfficeDetailsResponse details = new OfficeDetailsResponse(1, "0-1", List.of(shift));
        when(officeService.getOfficeDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/offices/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.number").value("0-1"))
                .andExpect(jsonPath("$.shifts").isArray())
                .andExpect(jsonPath("$.shifts.length()").value(1))
                .andExpect(jsonPath("$.shifts[0].id").value(100))
                .andExpect(jsonPath("$.shifts[0].doctor.id").value(10))
                .andExpect(jsonPath("$.shifts[0].doctor.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.shifts[0].doctor.lastName").value("Bupop"))
                .andExpect(jsonPath("$.shifts[0].doctor.specialization").value("SURGEON"))
                .andExpect(jsonPath("$.shifts[0].date").value("2026-12-19"))
                .andExpect(jsonPath("$.shifts[0].startTime").value("08:00:00"))
                .andExpect(jsonPath("$.shifts[0].endTime").value("12:00:00"));
    }

    @Test
    void shouldReturn404WhenOfficeDetailsNotFound() throws Exception {
        when(officeService.getOfficeDetails(99)).thenReturn(Optional.empty());

        // Kontroler rzuca ResponseStatusException(HttpStatus.NOT_FOUND) dla pustego Optionala
        mockMvc.perform(get("/offices/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateOfficeAndReturn201WhenRequestIsValid() throws Exception {
        OfficeResponse officeResponse = new OfficeResponse(1, "0-1");
        when(officeService.createOffice(any(CreateOfficeRequest.class))).thenReturn(officeResponse);

        String validJson = """
                {
                    "number": "0-1"
                }
                """;

        mockMvc.perform(post("/offices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.number").value("0-1"));
    }

    @Test
    void shouldReturn400WhenRequestPayloadIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "number": ""
                }
                """;

        // @Valid odrzuca puste/niepoprawne pole przed wywołaniem serwisu
        mockMvc.perform(post("/offices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(officeService, never()).createOffice(any());
    }

    @Test
    void shouldDeleteOfficeAndReturn204() throws Exception {
        mockMvc.perform(delete("/offices/1"))
                .andExpect(status().isNoContent());

        verify(officeService).deleteOffice(1);
    }
}
