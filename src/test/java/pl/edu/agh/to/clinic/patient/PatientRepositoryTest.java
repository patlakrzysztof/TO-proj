package pl.edu.agh.to.clinic.patient;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class PatientRepositoryTest {

    @Autowired // bo musimy uzyc prawdziwego repo, a nie mocka
    private PatientRepository patientRepository;

    @Test
    void checkIfFindsByPesel() {
        Patient arek = new Patient("Arkadiusz", "Bubop", "03310345610");

        patientRepository.save(arek);

        Optional<Patient> found = patientRepository.findByPesel("03310345610");
        // uwaga: jesli od razu po save zrobie findbypesel, to mozliwe ze hibernate
        // w ogole nie wysle zapytania do bazy tylko zwroci obiekt z ramu

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(arek.getId());
        assertThat(found.get().getFirstName()).isEqualTo("Arkadiusz");
    }

    @Test
    void checkIfExistsByPesel() {
        Patient arek = new Patient("Arkadiusz", "Bubop", "03310345610");

        patientRepository.save(arek);

        assertThat(patientRepository.existsByPesel("03310345610")).isTrue();
        assertThat(patientRepository.existsByPesel("90010100181")).isFalse();
    }
}
