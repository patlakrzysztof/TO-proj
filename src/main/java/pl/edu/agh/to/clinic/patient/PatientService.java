package pl.edu.agh.to.clinic.patient;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.patient.dtos.CreatePatientRequest;
import pl.edu.agh.to.clinic.patient.dtos.PatientDetailsResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getPatients() {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientByPesel(String pesel) {
        return patientRepository.findByPesel(pesel);
    }

    public Optional<PatientDetailsResponse> getPatientDetails(int id) {
        return patientRepository.findById(id).map(PatientDetailsResponse::from);
    }

    public void deletePatient(int id) {
        if(!patientRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");

        patientRepository.deleteById(id);
    }

    @Transactional
    public Patient createPatient(CreatePatientRequest req) {
        if(patientRepository.existsByPesel(req.pesel()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient with this pesel already exists");

        Patient patient = new Patient(req.firstName(), req.lastName(), req.pesel());
        return patientRepository.save(patient);
    }
}
