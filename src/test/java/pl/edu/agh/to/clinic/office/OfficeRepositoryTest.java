package pl.edu.agh.to.clinic.office;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
public class OfficeRepositoryTest {

    @Autowired
    private OfficeRepository officeRepository;

    @Test
    void checkIfCanFindByNumber() {
        Office office1 = new Office("0-3");

        officeRepository.save(office1);

        Optional<Office> found = officeRepository.findByNumber("0-3");

        assertThat(found).isPresent();
        assertThat(found.get().getNumber()).isEqualTo("0-3");
    }

    @Test
    void checkIfExistsByNumber() {
        Office office1 = new Office("0-3");

        officeRepository.save(office1);

        assertThat(officeRepository.existsByNumber("0-3")).isTrue();
        assertThat(officeRepository.existsByNumber("999")).isFalse();
    }
}
