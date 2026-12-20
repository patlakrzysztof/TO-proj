package pl.edu.agh.to.clinic.shift;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.doctor.Specialization;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorResponse;
import pl.edu.agh.to.clinic.office.dtos.OfficeResponse;
import pl.edu.agh.to.clinic.shift.dtos.CreateShiftRequest;
import pl.edu.agh.to.clinic.shift.dtos.ShiftDetailsResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShiftController.class)
class ShiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShiftService shiftService;

    private ShiftDetailsResponse createShiftResponse() {
        DoctorResponse doctor = new DoctorResponse(1, "Arkadiusz", "Bupop", Specialization.SURGEON);
        OfficeResponse office = new OfficeResponse(2, "0-1");
        return new ShiftDetailsResponse(
                10,
                doctor,
                office,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        );
    }

    @Test
    void shouldReturnAllShifts() throws Exception {
        when(shiftService.getShifts()).thenReturn(List.of(createShiftResponse()));

        mockMvc.perform(get("/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].doctor.id").value(1))
                .andExpect(jsonPath("$[0].doctor.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$[0].doctor.lastName").value("Bupop"))
                .andExpect(jsonPath("$[0].doctor.specialization").value("SURGEON"))
                .andExpect(jsonPath("$[0].office.id").value(2))
                .andExpect(jsonPath("$[0].office.number").value("0-1"))
                .andExpect(jsonPath("$[0].date").value("2026-12-19"))
                .andExpect(jsonPath("$[0].startTime").value("08:00:00"))
                .andExpect(jsonPath("$[0].endTime").value("12:00:00"));
    }

    @Test
    void shouldReturnEmptyListWhenNoShiftsExist() throws Exception {
        when(shiftService.getShifts()).thenReturn(List.of());

        mockMvc.perform(get("/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void shouldReturn200WhenShiftDetailsAreFound() throws Exception {
        when(shiftService.getShiftDetails(10)).thenReturn(Optional.of(createShiftResponse()));

        mockMvc.perform(get("/shifts/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.doctor.id").value(1))
                .andExpect(jsonPath("$.doctor.firstName").value("Arkadiusz"))
                .andExpect(jsonPath("$.doctor.lastName").value("Bupop"))
                .andExpect(jsonPath("$.doctor.specialization").value("SURGEON"))
                .andExpect(jsonPath("$.office.id").value(2))
                .andExpect(jsonPath("$.office.number").value("0-1"))
                .andExpect(jsonPath("$.date").value("2026-12-19"))
                .andExpect(jsonPath("$.startTime").value("08:00:00"))
                .andExpect(jsonPath("$.endTime").value("12:00:00"));
    }

    @Test
    void shouldReturn404WhenShiftDetailsNotFound() throws Exception {
        when(shiftService.getShiftDetails(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/shifts/99"))
                .andExpect(status().isNotFound())
                .andExpect(status().reason("Shift not found"));
    }

    @Test
    void shouldCreateShiftAndReturn201WhenRequestIsValid() throws Exception {
        when(shiftService.createShift(any(CreateShiftRequest.class))).thenReturn(createShiftResponse());

        String validJson = """
                {
                    "doctorId": 1,
                    "officeId": 2,
                    "date": "2026-12-19",
                    "startTime": "08:00",
                    "endTime": "12:00"
                }
                """;

        mockMvc.perform(post("/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.doctor.id").value(1))
                .andExpect(jsonPath("$.office.id").value(2))
                .andExpect(jsonPath("$.date").value("2026-12-19"))
                .andExpect(jsonPath("$.startTime").value("08:00:00"))
                .andExpect(jsonPath("$.endTime").value("12:00:00"));

        verify(shiftService).createShift(new CreateShiftRequest(
                1, 2,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        ));
    }

    @Test
    void shouldReturn400WhenRequiredFieldIsNull() throws Exception {
        String invalidJson = """
                {
                    "doctorId": null,
                    "officeId": 2,
                    "date": "2026-12-19",
                    "startTime": "08:00",
                    "endTime": "12:00"
                }
                """;

        // @Valid odrzuca brakujące pola (@NotNull) przed wywołaniem serwisu
        mockMvc.perform(post("/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(shiftService, never()).createShift(any());
    }

    @Test
    void shouldReturn400WhenTimeFormatIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "doctorId": 1,
                    "officeId": 2,
                    "date": "2026-12-19",
                    "startTime": "25:00",
                    "endTime": "12:00"
                }
                """;

        mockMvc.perform(post("/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(shiftService, never()).createShift(any());
    }

    @Test
    void shouldReturn400WhenStartTimeIsNotBeforeEndTime() throws Exception {
        when(shiftService.createShift(any(CreateShiftRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift start time must be before end time"));

        String jsonWithInvalidRange = """
                {
                    "doctorId": 1,
                    "officeId": 2,
                    "date": "2026-12-19",
                    "startTime": "12:00",
                    "endTime": "08:00"
                }
                """;

        mockMvc.perform(post("/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonWithInvalidRange))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason("Shift start time must be before end time"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Doctor not found", "Office not found"})
    void shouldReturn404WhenDoctorOrOfficeNotFound(String reason) throws Exception {
        when(shiftService.createShift(any(CreateShiftRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, reason));

        String validJson = """
                {
                    "doctorId": 99,
                    "officeId": 2,
                    "date": "2026-12-19",
                    "startTime": "08:00",
                    "endTime": "12:00"
                }
                """;

        mockMvc.perform(post("/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isNotFound())
                .andExpect(status().reason(reason));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Doctor already has a shift at this time",
            "There is a shift in this office at this time"
    })
    void shouldReturn409WhenShiftOverlaps(String reason) throws Exception {
        when(shiftService.createShift(any(CreateShiftRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, reason));

        String validJson = """
                {
                    "doctorId": 1,
                    "officeId": 2,
                    "date": "2026-12-19",
                    "startTime": "08:00",
                    "endTime": "12:00"
                }
                """;

        mockMvc.perform(post("/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isConflict())
                .andExpect(status().reason(reason));
    }


    @Test
    void shouldDeleteShiftAndReturn204() throws Exception {
        mockMvc.perform(delete("/shifts/1"))
                .andExpect(status().isNoContent());

        verify(shiftService).deleteShift(1);
    }

    @Test
    void shouldReturn404WhenDeletingNonExistentShift() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found"))
                .when(shiftService).deleteShift(99);

        mockMvc.perform(delete("/shifts/99"))
                .andExpect(status().isNotFound())
                .andExpect(status().reason("Shift not found"));

        verify(shiftService).deleteShift(99);
    }
}