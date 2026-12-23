package pl.edu.agh.to.clinic.patient;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.patient.dtos.CreatePatientRequest;
import pl.edu.agh.to.clinic.patient.dtos.PatientDetailsResponse;
import pl.edu.agh.to.clinic.patient.dtos.PatientResponse;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PatientService {
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<PatientResponse> getPatients() {
        return patientRepository.findAll().stream().map(PatientResponse::from).toList();
    }

    public Optional<PatientResponse> getPatientByPesel(String pesel) {
        return patientRepository.findByPesel(pesel).map(PatientResponse::from);
    }

    public Optional<PatientDetailsResponse> getPatientDetails(int id) {
        return patientRepository.findById(id).map(PatientDetailsResponse::from);
    }

    @Transactional
    public void deletePatient(int id) {
        if(!patientRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");

        patientRepository.deleteById(id);
    }

    @Transactional
    public PatientResponse createPatient(CreatePatientRequest req) {
        if(patientRepository.existsByPesel(req.pesel()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient with this pesel already exists");

        Patient patient = new Patient(req.firstName(), req.lastName(), req.pesel());

        return PatientResponse.from(patientRepository.save(patient));
    }
}
