package pl.edu.agh.to.clinic.doctor;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;


@Configuration
public class DoctorConfigurator {
    private final DoctorRepository doctorRepository;

    public DoctorConfigurator(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @PostConstruct
    private void initDoctors() {
        if(doctorRepository.count() == 0) {
            Doctor doc1 = new Doctor("Mietek", "Partyczny", "5425740", Specialization.SURGEON);
            Doctor doc2 = new Doctor("Patryk", "Pochwalony", "5630144", Specialization.PSYCHIATRIST);

            doctorRepository.save(doc1);
            doctorRepository.save(doc2);
        }
    }
}

