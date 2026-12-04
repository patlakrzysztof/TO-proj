package pl.edu.agh.to.clinic.patient;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.patient.dtos.CreatePatientRequest;
import pl.edu.agh.to.clinic.patient.dtos.PatientDetailsResponse;

import java.util.List;

@RestController
@RequestMapping(path="patients")
public class PatientController {
    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<Patient> getPatients(@RequestParam(required=false) String pesel) {
        if(pesel != null)
            return patientService.getPatientByPesel(pesel).map(List::of).orElse(List.of());
        else
            return patientService.getPatients();
    }

    @GetMapping("/{id}")
    public PatientDetailsResponse getPatientDetailsById(@PathVariable int id) {
        return patientService.getPatientDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient createPatient(@Valid @RequestBody CreatePatientRequest req) {
        return patientService.createPatient(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePatient(@PathVariable int id) {
        patientService.deletePatient(id);
    }
}
