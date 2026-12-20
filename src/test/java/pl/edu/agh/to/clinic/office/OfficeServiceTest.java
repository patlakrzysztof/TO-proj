package pl.edu.agh.to.clinic.office;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.shift.ShiftRepository;
import pl.edu.agh.to.clinic.office.dtos.CreateOfficeRequest;
import pl.edu.agh.to.clinic.office.dtos.OfficeResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfficeServiceTest {

    @Mock
    private OfficeRepository officeRepository;

    @Mock
    private ShiftRepository shiftRepository;

    @InjectMocks
    private OfficeService officeService;

    @Test
    void shouldCreateOfficeWhenNumberDoesNotExist() {
        CreateOfficeRequest req = new CreateOfficeRequest("0-1");
        when(officeRepository.existsByNumber("0-1")).thenReturn(false);
        // zwracamy ten sam obiekt ktory serwis przekazal do zapisu
        when(officeRepository.save(any(Office.class))).thenAnswer(inv -> inv.getArgument(0));

        OfficeResponse created = officeService.createOffice(req);

        assertThat(created.number()).isEqualTo("0-1");
        verify(officeRepository).save(any(Office.class));
    }

    @Test
    void shouldThrowConflictWhenOfficeNumberAlreadyExists() {
        CreateOfficeRequest req = new CreateOfficeRequest("0-1");
        when(officeRepository.existsByNumber("0-1")).thenReturn(true);

        // ma zwrocic status 409
        assertThatThrownBy(() -> officeService.createOffice(req))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(officeRepository, never()).save(any());
    }

    @Test
    void shouldDeleteOfficeWhenExists() {
        when(officeRepository.existsById(1)).thenReturn(true);
        when(shiftRepository.existsByOfficeId(1)).thenReturn(false);

        officeService.deleteOffice(1);

        verify(officeRepository).deleteById(1);
    }

    @Test
    void shouldThrowConflictWhenDeletingOfficeWithShift() {
        when(officeRepository.existsById(1)).thenReturn(true);
        when(shiftRepository.existsByOfficeId(1)).thenReturn(true);

        // ma byc status 409
        assertThatThrownBy(() -> officeService.deleteOffice(1))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(officeRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonExistentOffice() {
        when(officeRepository.existsById(99)).thenReturn(false);

        // ma byc status 404
        assertThatThrownBy(() -> officeService.deleteOffice(99))
                .isInstanceOf(ResponseStatusException.class)
                // wycoagamy z tego wyjatku status code
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                // sprawdzamy ze ten kod to 404
                .isEqualTo(HttpStatus.NOT_FOUND);

        // upewniamy sie ze service przerwal prace i nie probowal nic usuwac z bazy
        verify(officeRepository, never()).deleteById(any());
    }
}