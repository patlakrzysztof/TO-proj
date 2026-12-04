package pl.edu.agh.to.clinic.patient;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {

    public List<Patient> getPatients() {
        return List.of(new Patient("Adam", "Bochynski", "620001292200"));
    }
}
