package pl.edu.agh.to.clinic.office;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OfficeRepository extends JpaRepository<Office, Integer> {
    Optional<Office> findByNumber(String number);
    boolean existsByNumber(String number);
}
