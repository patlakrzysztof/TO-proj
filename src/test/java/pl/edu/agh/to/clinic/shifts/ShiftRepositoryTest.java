package pl.edu.agh.to.clinic.shifts;

import org.assertj.core.api.AbstractBooleanArrayAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.doctor.DoctorRepository;
import pl.edu.agh.to.clinic.doctor.Specialization;
import pl.edu.agh.to.clinic.office.Office;
import pl.edu.agh.to.clinic.office.OfficeRepository;
import pl.edu.agh.to.clinic.shift.Shift;
import pl.edu.agh.to.clinic.shift.ShiftRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class ShiftRepositoryTest {

    @Autowired
    private ShiftRepository shiftRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private OfficeRepository officeRepository;

    private Doctor doctor1;
    private Doctor doctor2;
    private Office office1;
    private Office office2;

    @BeforeEach
    void setUp() {
        doctor1 = doctorRepository.save(new Doctor("Arkadiusz", "Bupop", "5425740", Specialization.SURGEON));
        doctor2 = doctorRepository.save(new Doctor("Jan", "Kowalski", "5630144", Specialization.SURGEON));
        office1 = officeRepository.save(new Office("0-1"));
        office2 = officeRepository.save(new Office("0-2"));
    }

    @Test
    void shouldReturnTrueWhenShiftExistsByDoctorId() {
        shiftRepository.save(new Shift(
                doctor1, office1,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        ));

        assertThat(shiftRepository.existsByDoctorId(doctor1.getId())).isTrue();
    }

    @Test
    void shouldReturnFalseWhenShiftDoesNotExistByDoctorId() {
        shiftRepository.save(new Shift(
                doctor1, office1,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        ));

        assertThat(shiftRepository.existsByDoctorId(doctor2.getId())).isFalse();
        assertThat(shiftRepository.existsByDoctorId(999)).isFalse();
    }

    @Test
    void shouldReturnTrueWhenShiftExistsByOfficeId() {
        shiftRepository.save(new Shift(
                doctor1, office1,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        ));

        assertThat(shiftRepository.existsByOfficeId(office1.getId())).isTrue();
    }

    @Test
    void shouldReturnFalseWhenShiftDoesNotExistByOfficeId() {
        shiftRepository.save(new Shift(
                doctor1, office1,
                LocalDate.of(2026, 12, 19),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        ));

        assertThat(shiftRepository.existsByOfficeId(office2.getId())).isFalse();
        assertThat(shiftRepository.existsByOfficeId(999)).isFalse();
    }

    @Test
    void shouldFindAllShiftsByDoctorIdAndDate() {
        LocalDate targetDate = LocalDate.of(2026, 12, 19);
        LocalDate otherDate = LocalDate.of(2026, 12, 20);

        Shift matching1 = shiftRepository.save(new Shift(doctor1, office1, targetDate, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        Shift matching2 = shiftRepository.save(new Shift(doctor1, office2, targetDate, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        shiftRepository.save(new Shift(doctor1, office1, otherDate, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        shiftRepository.save(new Shift(doctor2, office2, targetDate, LocalTime.of(12, 0), LocalTime.of(14, 0)));

        List<Shift> result = shiftRepository.findAllByDoctorIdAndDate(doctor1.getId(), targetDate);
        List<Integer> resultIds = result.stream().map(Shift::getId).toList();

        assertThat(resultIds).containsExactlyInAnyOrder(matching1.getId(), matching2.getId());
    }

    @Test
    void shouldFindAllShiftsByOfficeIdAndDate() {
        LocalDate targetDate = LocalDate.of(2026, 12, 19);
        LocalDate otherDate = LocalDate.of(2026, 12, 20);

        Shift matching1 = shiftRepository.save(new Shift(doctor1, office1, targetDate, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        Shift matching2 = shiftRepository.save(new Shift(doctor2, office1, targetDate, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        shiftRepository.save(new Shift(doctor1, office1, otherDate, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        shiftRepository.save(new Shift(doctor2, office2, targetDate, LocalTime.of(12, 0), LocalTime.of(14, 0)));

        List<Shift> result = shiftRepository.findAllByOfficeIdAndDate(office1.getId(), targetDate);
        List<Integer> resultIds = result.stream().map(Shift::getId).toList();

        assertThat(resultIds).containsExactlyInAnyOrder(matching1.getId(), matching2.getId());
    }

}
