package pl.edu.agh.to.clinic.shift;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.doctor.DoctorRepository;
import pl.edu.agh.to.clinic.doctor.Specialization;
import pl.edu.agh.to.clinic.office.Office;
import pl.edu.agh.to.clinic.office.OfficeRepository;
import pl.edu.agh.to.clinic.shift.dtos.CreateShiftRequest;
import pl.edu.agh.to.clinic.shift.dtos.ShiftDetailsResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShiftServiceTest {

    private static final LocalDate SHIFT_DATE = LocalDate.of(2026, 12, 19);

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private OfficeRepository officeRepository;

    @InjectMocks
    private ShiftService shiftService;


    @Test
    void shouldReturnAllShiftsWhenShiftsExist() {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop","1234567", Specialization.SURGEON);
        Office office = new Office("0-1");
        Shift shift = new Shift(doctor, office, SHIFT_DATE, LocalTime.of(8, 0), LocalTime.of(12, 0));
        ReflectionTestUtils.setField(doctor, "id", 1);
        ReflectionTestUtils.setField(office, "id", 2);
        ReflectionTestUtils.setField(shift, "id", 10);
        when(shiftRepository.findAll()).thenReturn(List.of(shift));

        List<ShiftDetailsResponse> result = shiftService.getShifts();

        assertThat(result).hasSize(1);
        ShiftDetailsResponse response = result.get(0);
        assertThat(response.id()).isEqualTo(10);
        assertThat(response.doctor().id()).isEqualTo(1);
        assertThat(response.doctor().firstName()).isEqualTo("Arkadiusz");
        assertThat(response.doctor().lastName()).isEqualTo("Bupop");
        assertThat(response.doctor().specialization()).isEqualTo(Specialization.SURGEON);
        assertThat(response.office().id()).isEqualTo(2);
        assertThat(response.office().number()).isEqualTo("0-1");
        assertThat(response.date()).isEqualTo(SHIFT_DATE);
        assertThat(response.startTime()).isEqualTo(LocalTime.of(8, 0));
        assertThat(response.endTime()).isEqualTo(LocalTime.of(12, 0));
    }

    @Test
    void shouldReturnEmptyListWhenNoShiftsExist() {
        when(shiftRepository.findAll()).thenReturn(List.of());

        List<ShiftDetailsResponse> result = shiftService.getShifts();

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnShiftDetailsWhenShiftExists() {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop","1234567", Specialization.SURGEON);
        Office office = new Office("0-1");
        Shift shift = new Shift(doctor, office, SHIFT_DATE, LocalTime.of(8, 0), LocalTime.of(12, 0));
        when(shiftRepository.findById(10)).thenReturn(Optional.of(shift));

        Optional<ShiftDetailsResponse> result = shiftService.getShiftDetails(10);

        assertThat(result).isPresent();
        assertThat(result.get().doctor().lastName()).isEqualTo("Bupop");
        assertThat(result.get().office().number()).isEqualTo("0-1");
        assertThat(result.get().date()).isEqualTo(SHIFT_DATE);
        assertThat(result.get().startTime()).isEqualTo(LocalTime.of(8, 0));
        assertThat(result.get().endTime()).isEqualTo(LocalTime.of(12, 0));
    }

    @Test
    void shouldReturnEmptyOptionalWhenShiftDoesNotExist() {
        when(shiftRepository.findById(99)).thenReturn(Optional.empty());

        Optional<ShiftDetailsResponse> result = shiftService.getShiftDetails(99);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldCreateShiftWhenRequestIsValid() {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "1234567", Specialization.SURGEON);
        Office office = new Office("0-1");
        CreateShiftRequest req = new CreateShiftRequest(1, 2, SHIFT_DATE, LocalTime.of(8, 0), LocalTime.of(12, 0));

        when(doctorRepository.findById(1)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(2)).thenReturn(Optional.of(office));
        when(shiftRepository.findAllByDoctorIdAndDate(1, SHIFT_DATE)).thenReturn(List.of());
        when(shiftRepository.findAllByOfficeIdAndDate(2, SHIFT_DATE)).thenReturn(List.of());
        when(shiftRepository.save(any(Shift.class))).thenAnswer(inv -> inv.getArgument(0));

        ShiftDetailsResponse created = shiftService.createShift(req);

        assertThat(created.doctor().lastName()).isEqualTo("Bupop");
        assertThat(created.office().number()).isEqualTo("0-1");
        assertThat(created.date()).isEqualTo(SHIFT_DATE);
        assertThat(created.startTime()).isEqualTo(LocalTime.of(8, 0));
        assertThat(created.endTime()).isEqualTo(LocalTime.of(12, 0));

        verify(shiftRepository).save(argThat(shift ->
                shift.getDoctor() == doctor &&
                        shift.getOffice() == office &&
                        shift.getDate().equals(SHIFT_DATE) &&
                        shift.getStartTime().equals(LocalTime.of(8, 0)) &&
                        shift.getEndTime().equals(LocalTime.of(12, 0))
        ));
    }

    // uruchamia ten sam test dla roznych zmiennych
    @ParameterizedTest
    @CsvSource({
            "10:00, 10:00", // zerowy czas trwania
            "12:00, 10:00"  // start po zakończeniu
    })
    void shouldThrowBadRequestWhenStartTimeIsNotBeforeEndTime(LocalTime start, LocalTime end) {
        CreateShiftRequest req = new CreateShiftRequest(1, 2, SHIFT_DATE, start, end);

        assertThatThrownBy(() -> shiftService.createShift(req))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> {
                    assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(ex.getReason()).isEqualTo("Shift start time must be before end time");
                });

        verifyNoInteractions(doctorRepository, officeRepository, shiftRepository);
    }

    @Test
    void shouldThrowNotFoundWhenDoctorDoesNotExist() {
        CreateShiftRequest req = new CreateShiftRequest(99, 2, SHIFT_DATE, LocalTime.of(8, 0), LocalTime.of(12, 0));

        when(doctorRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shiftService.createShift(req))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> {
                    assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(ex.getReason()).isEqualTo("Doctor not found");
                });

        verify(shiftRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenOfficeDoesNotExist() {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "1234567", Specialization.SURGEON);
        CreateShiftRequest req = new CreateShiftRequest(1, 99, SHIFT_DATE, LocalTime.of(8, 0), LocalTime.of(12, 0));

        when(doctorRepository.findById(1)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shiftService.createShift(req))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> {
                    assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(ex.getReason()).isEqualTo("Office not found");
                });

        verify(shiftRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "09:00, 11:00", // nachodzenie od lewej (w tył)
            "11:00, 13:00", // nachodzenie od prawej (w przód)
            "10:00, 12:00", // identyczny przedział
            "10:30, 11:30", // zawiera się w istniejącym
            "08:00, 14:00"  // otacza istniejący
    })
    void shouldThrowConflictWhenDoctorHasOverlappingShift(LocalTime newStart, LocalTime newEnd) {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "1234567", Specialization.SURGEON);
        Office office = new Office("0-1");
        Shift existingShift = new Shift(doctor, office, SHIFT_DATE, LocalTime.of(10, 0), LocalTime.of(12, 0));
        CreateShiftRequest req = new CreateShiftRequest(1, 2, SHIFT_DATE, newStart, newEnd);

        when(doctorRepository.findById(1)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(2)).thenReturn(Optional.of(office));
        when(shiftRepository.findAllByDoctorIdAndDate(1, SHIFT_DATE)).thenReturn(List.of(existingShift));

        assertThatThrownBy(() -> shiftService.createShift(req))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> {
                    assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(ex.getReason()).isEqualTo("Doctor already has a shift at this time");
                });

        verify(shiftRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "09:00, 11:00", // nachodzenie od lewej (w tył)
            "11:00, 13:00", // nachodzenie od prawej (w przód)
            "10:00, 12:00", // identyczny przedział
            "10:30, 11:30", // zawiera się w istniejącym
            "08:00, 14:00"  // otacza istniejący
    })
    void shouldThrowConflictWhenOfficeHasOverlappingShift(LocalTime newStart, LocalTime newEnd) {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "1234567", Specialization.SURGEON);
        Office office = new Office("0-1");
        Shift existingShift = new Shift(doctor, office, SHIFT_DATE, LocalTime.of(10, 0), LocalTime.of(12, 0));
        CreateShiftRequest req = new CreateShiftRequest(1, 2, SHIFT_DATE, newStart,newEnd);

        when(doctorRepository.findById(1)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(2)).thenReturn(Optional.of(office));
        when(shiftRepository.findAllByDoctorIdAndDate(1, SHIFT_DATE)).thenReturn(List.of());
        when(shiftRepository.findAllByOfficeIdAndDate(2, SHIFT_DATE)).thenReturn(List.of(existingShift));

        assertThatThrownBy(() -> shiftService.createShift(req))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> {
                    assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(ex.getReason()).isEqualTo("There is a shift in this office at this time");
                });

        verify(shiftRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "08:00, 10:00", // styk lewostronny (kończy się równo ze startem)
            "12:00, 14:00"  // styk prawostronny (zaczyna się równo z końcem)
    })
    void shouldAllowCreatingShiftAdjacentToExistingShift(LocalTime newStart, LocalTime newEnd) {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "1234567", Specialization.SURGEON);
        Office office = new Office("0-1");
        Shift existingShift = new Shift(doctor, office, SHIFT_DATE, LocalTime.of(10, 0), LocalTime.of(12, 0));
        CreateShiftRequest req = new CreateShiftRequest(1, 2, SHIFT_DATE, newStart, newEnd);

        when(doctorRepository.findById(1)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(2)).thenReturn(Optional.of(office));
        when(shiftRepository.findAllByDoctorIdAndDate(1, SHIFT_DATE)).thenReturn(List.of(existingShift));
        when(shiftRepository.findAllByOfficeIdAndDate(2, SHIFT_DATE)).thenReturn(List.of(existingShift));
        when(shiftRepository.save(any(Shift.class))).thenAnswer(inv -> inv.getArgument(0));

        ShiftDetailsResponse created = shiftService.createShift(req);

        assertThat(created.startTime()).isEqualTo(newStart);
        assertThat(created.endTime()).isEqualTo(newEnd);
        verify(shiftRepository).save(any(Shift.class));
    }

    @Test
    void shouldDeleteShiftWhenExists() {
        when(shiftRepository.existsById(1)).thenReturn(true);

        shiftService.deleteShift(1);

        verify(shiftRepository).deleteById(1);
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonExistentShift() {
        when(shiftRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> shiftService.deleteShift(99))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> {
                    assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(ex.getReason()).isEqualTo("Shift not found");
                });

        verify(shiftRepository, never()).deleteById(any());
    }

}
