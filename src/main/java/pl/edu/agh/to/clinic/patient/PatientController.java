package pl.edu.agh.to.clinic.patient;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.edu.agh.to.clinic.patient.dtos.CreatePatientRequest;

import java.net.URI;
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
    public Patient getPatientById(@PathVariable int id) {
        return patientService.getPatientById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient createPatient(@Valid @RequestBody CreatePatientRequest req) {
        return patientService.createPatient(req);
    }
}
