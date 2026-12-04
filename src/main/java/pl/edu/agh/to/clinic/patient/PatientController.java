package pl.edu.agh.to.clinic.patient;

import org.springframework.web.bind.annotation.*;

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

}
