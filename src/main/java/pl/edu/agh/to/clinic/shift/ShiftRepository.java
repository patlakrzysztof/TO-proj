package pl.edu.agh.to.clinic.shift;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.edu.agh.to.clinic.office.Office;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Integer> {
//    @Query("""
//              """)
//    boolean doctorHasOverlappingShift();
//
//    @Query("""
//              """)
//    boolean officeHasOverlappingShift();
}
