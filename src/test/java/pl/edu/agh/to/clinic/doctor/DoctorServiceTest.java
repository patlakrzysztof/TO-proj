package pl.edu.agh.to.clinic.doctor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.shift.ShiftRepository;
import pl.edu.agh.to.clinic.doctor.dtos.CreateDoctorRequest;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ShiftRepository shiftRepository;

    @InjectMocks
    private DoctorService doctorService;

    @Test
    void shouldCreateDoctorWhenPwzDoesNotExist() {
        CreateDoctorRequest req = new CreateDoctorRequest("Arkadiusz", "Bupop", "4301371", Specialization.SURGEON);
        when(doctorRepository.existsByPwz("4301371")).thenReturn(false);
        // zwracamy ten sam obiekt ktory serwis przekazal do zapisu w repozytorium
        when(doctorRepository.save(any(Doctor.class))).thenAnswer(inv -> inv.getArgument(0));

        DoctorResponse created = doctorService.createDoctor(req);

        assertThat(created.firstName()).isEqualTo("Arkadiusz");
        assertThat(created.lastName()).isEqualTo("Bupop");
        assertThat(created.specialization()).isEqualTo(Specialization.SURGEON);
        verify(doctorRepository).save(argThat(doctor ->
                doctor.getFirstName().equals("Arkadiusz") &&
                        doctor.getLastName().equals("Bupop") &&
                        doctor.getPwz().equals("4301371") &&
                        doctor.getSpecialization() == Specialization.SURGEON
        ));
    }

    @Test
    void shouldThrowConflictWhenPwzAlreadyExists() {
        CreateDoctorRequest req = new CreateDoctorRequest("Arkadiusz", "Bupop", "4301371", Specialization.SURGEON);
        when(doctorRepository.existsByPwz("4301371")).thenReturn(true);

        // 409 CONFLICT
        assertThatThrownBy(() -> doctorService.createDoctor(req))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(doctorRepository, never()).save(any());
    }

    @Test
    void shouldDeleteDoctorWhenExists() {
        when(doctorRepository.existsById(1)).thenReturn(true);
        when(shiftRepository.existsByDoctorId(1)).thenReturn(false);

        doctorService.deleteDoctor(1);

        verify(doctorRepository).deleteById(1);

    }

    @Test
    void shouldThrowConflictWhenDeletingDoctorWithExistingShift() {
        when(doctorRepository.existsById(1)).thenReturn(true);
        when(shiftRepository.existsByDoctorId(1)).thenReturn(true);

        // 409 CONFLICT
        assertThatThrownBy(() -> doctorService.deleteDoctor(1))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(doctorRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonExistentDoctor() {
        when(doctorRepository.existsById(99)).thenReturn(false);

        // 404
        assertThatThrownBy(() -> doctorService.deleteDoctor(99))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(doctorRepository, never()).deleteById(any());
    }
}