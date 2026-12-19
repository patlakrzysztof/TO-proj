package pl.edu.agh.to.clinic.shift;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.edu.agh.to.clinic.office.Office;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Integer> {
    boolean existsByDoctorId(Integer doctorId);

    boolean existsByOfficeId(Integer officeId);

    List<Shift> findAllByDoctorIdAndDate(Integer doctorId, LocalDate date);

    List<Shift> findAllByOfficeIdAndDate(Integer officeId, LocalDate date);
}
