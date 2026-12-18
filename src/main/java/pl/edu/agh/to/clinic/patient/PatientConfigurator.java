package pl.edu.agh.to.clinic.patient;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PatientConfigurator {
    private final PatientRepository patientRepository;

    public PatientConfigurator(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @PostConstruct
    private void initPatients() {
        if(patientRepository.count() == 0) {
            Patient adam = new Patient("Adam", "Blasinski", "02310345613");
            Patient julka = new Patient("Julia", "Sucha", "05312621224");

            patientRepository.save(adam);
            patientRepository.save(julka);
        }
    }
}
