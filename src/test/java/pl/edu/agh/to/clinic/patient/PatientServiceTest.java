package pl.edu.agh.to.clinic.patient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.patient.dtos.CreatePatientRequest;
import pl.edu.agh.to.clinic.patient.dtos.PatientResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService; // prawdziwy serwis ze wstrzyknietym mockiem

    @Test
    void shouldCreatePatientWhenPeselDoesNotExist() {
        CreatePatientRequest req = new CreatePatientRequest("Jan", "Kowalski", "90010100181");
        when(patientRepository.existsByPesel("90010100181")).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        PatientResponse created = patientService.createPatient(req);

        assertThat(created.firstName()).isEqualTo("Jan");
        assertThat(created.pesel()).isEqualTo("90010100181");
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void shouldThrowConflictWhenPeselAlreadyExists() {
        CreatePatientRequest req = new CreatePatientRequest("Jan", "Kowalski", "90010100181");
        when(patientRepository.existsByPesel("90010100181")).thenReturn(true);

        assertThatThrownBy(() -> patientService.createPatient(req))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(patientRepository, never()).save(any());
    }

    @Test
    void shouldDeletePatientWhenExists() {
        when(patientRepository.existsById(1)).thenReturn(true);

        patientService.deletePatient(1);

        verify(patientRepository).deleteById(1);
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonExistentPatient() {
        when(patientRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> patientService.deletePatient(99))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(patientRepository, never()).deleteById(any());
    }
}