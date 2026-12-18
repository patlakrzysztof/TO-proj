package pl.edu.agh.to.clinic.patient;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.edu.agh.to.clinic.patient.dtos.CreatePatientRequest;
import pl.edu.agh.to.clinic.patient.dtos.PatientDetailsResponse;
import pl.edu.agh.to.clinic.patient.dtos.PatientResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PatientController.class)
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc; // symulator przegladarki, wsn udawany klient

    @MockitoBean
    private PatientService patientService;

    @Test
    void shouldReturnAllPatientsWhenPeselIsNotGiven() throws Exception {
        Patient p1 = new Patient("Jan", "Kowalski", "90010100181");
        PatientResponse patientResponse = PatientResponse.from(p1);
        when(patientService.getPatients()).thenReturn(List.of(patientResponse));

        // po listof:
//        [
//        {
//            "id": 0,
//                "firstName": "Jan",
//                "lastName": "Kowalski",
//                "pesel": "90010100181"
//        }
//        ]

        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jan"));

        verify(patientService).getPatients();
        verify(patientService, never()).getPatientByPesel(any());
    }

    @Test
    void shouldReturn200WhenPatientDetailsAreFound() throws Exception {
        PatientDetailsResponse details = new PatientDetailsResponse(1, "Jan", "Kowalski",
                "90010100181", LocalDate.of(1990, 1, 1),
                36, "MALE");
        when(patientService.getPatientDetails(1)).thenReturn(Optional.of(details));

        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isOk()) // 200
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.pesel").value("90010100181"))
                .andExpect(jsonPath("$.birthDate").value("1990-01-01"))
                .andExpect(jsonPath("$.age").value(36))
                .andExpect(jsonPath("$.gender").value("MALE"));
    }

    @Test
    void shouldReturn404WhenPatientDetailsNotFound() throws Exception {
        when(patientService.getPatientDetails(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/patients/99"))
                .andExpect(status().isNotFound()); // 404 to not found
    }

    @Test
    void shouldCreatePatientAndReturn201WhenRequestIsValid() throws Exception {
        Patient saved = new Patient("Arkadiusz", "Bubop", "03310345610");
        PatientResponse patientResponse = PatientResponse.from(saved);
        when(patientService.createPatient(any(CreatePatientRequest.class))).thenReturn(patientResponse);

        String validJson = """
                {
                    "firstName": "Arkadiusz",
                    "lastName": "Bubop",
                    "pesel": "03310345610"
                }
                """;
        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pesel").value("03310345610"));
    }

    @Test
    void shouldReturn400WhenRequestPayloadIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "firstName": "",
                    "lastName": "Bubop",
                    "pesel": "123"
                }
                """;

        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(patientService, never()).createPatient(any());
    }

    @Test
    void shouldDeletePatientAndReturn204() throws Exception {
        mockMvc.perform(delete("/patients/1"))
                .andExpect(status().isNoContent());

        verify(patientService).deletePatient(1);
    }
}
