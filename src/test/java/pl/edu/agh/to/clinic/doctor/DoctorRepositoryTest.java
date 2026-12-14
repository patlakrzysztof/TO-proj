package pl.edu.agh.to.clinic.doctor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class DoctorRepositoryTest {

    @Autowired
    private DoctorRepository doctorRepository;

    @Test
    void shouldFindDoctorByPwz() {
        Doctor doctor = new Doctor("Arkadiusz", "Bupop", "4301371", Specialization.CARDIOLOGIST);
        doctorRepository.save(doctor);

        Optional<Doctor> found = doctorRepository.findByPwz("4301371");

        assertThat(found).isPresent();
        assertThat(found.get().getPwz()).isEqualTo("4301371");
    }

    @Test
    void shouldReturnEmptyWhenDoctorPwzDoesNotExist() {
        Optional<Doctor> found = doctorRepository.findByPwz("9999999");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfDoctorExistsByPwz() {
        Doctor doctor = new Doctor("Anna", "Nowak", "5425740", Specialization.PEDIATRICIAN);
        doctorRepository.save(doctor);

        assertThat(doctorRepository.existsByPwz("5425740")).isTrue();
        assertThat(doctorRepository.existsByPwz("0000000")).isFalse();
    }
}