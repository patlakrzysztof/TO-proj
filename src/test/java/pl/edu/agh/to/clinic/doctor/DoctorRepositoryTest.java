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
        Doctor doctor = new Doctor("Jan", "Kowalski", "1234567", "Cardiologist");
        doctorRepository.save(doctor);

        Optional<Doctor> found = doctorRepository.findByPwz("1234567");

        assertThat(found).isPresent();
        assertThat(found.get().getPwz()).isEqualTo("1234567");
    }

    @Test
    void shouldReturnEmptyWhenDoctorPwzDoesNotExist() {
        Optional<Doctor> found = doctorRepository.findByPwz("9999999");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfDoctorExistsByPwz() {
        Doctor doctor = new Doctor("Anna", "Nowak", "7654321", "Pediatrist");
        doctorRepository.save(doctor);

        assertThat(doctorRepository.existsByPwz("7654321")).isTrue();
        assertThat(doctorRepository.existsByPwz("0000000")).isFalse();
    }
}