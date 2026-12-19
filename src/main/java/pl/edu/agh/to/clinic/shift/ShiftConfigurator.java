package pl.edu.agh.to.clinic.shift;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import pl.edu.agh.to.clinic.doctor.DoctorRepository;
import pl.edu.agh.to.clinic.office.OfficeRepository;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.office.Office;

import java.time.LocalDate;
import java.time.LocalTime;

@Configuration
public class ShiftConfigurator {
    private final ShiftRepository shiftRepository;
    private final DoctorRepository doctorRepository;
    private final OfficeRepository officeRepository;

    public ShiftConfigurator(ShiftRepository shiftRepository,
                             DoctorRepository doctorRepository,
                             OfficeRepository officeRepository) {
        this.shiftRepository = shiftRepository;
        this.doctorRepository = doctorRepository;
        this.officeRepository = officeRepository;
    }

    @PostConstruct
    private void initShifts() {
        if(shiftRepository.count() == 0){
            Doctor doctor1 = doctorRepository.findByPwz("5425740").orElse(null);
            Doctor doctor2 = doctorRepository.findByPwz("5630144").orElse(null);
            Office office1 = officeRepository.findByNumber("0-1").orElse(null);
            Office office2 = officeRepository.findByNumber("0-2").orElse(null);

            if(doctor1 == null || doctor2 == null || office1 == null || office2 == null){
                return;
            }

            LocalDate tomorrow = LocalDate.now().plusDays(1);

            shiftRepository.save(new Shift(doctor1, office1, tomorrow, LocalTime.of(8, 0), LocalTime.of(13, 0)));
            shiftRepository.save(new Shift(doctor2, office2, tomorrow, LocalTime.of(7, 0), LocalTime.of(14, 0)));
            shiftRepository.save(new Shift(doctor2, office1, tomorrow, LocalTime.of(13, 0), LocalTime.of(18, 0)));
        }
    }
}
