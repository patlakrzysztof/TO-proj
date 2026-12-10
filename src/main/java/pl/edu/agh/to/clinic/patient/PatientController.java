package pl.edu.agh.to.clinic.patient;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.to.clinic.patient.dtos.CreatePatientRequest;
import pl.edu.agh.to.clinic.patient.dtos.PatientDetailsResponse;
import pl.edu.agh.to.clinic.patient.dtos.PatientResponse;

import java.util.List;

@RestController
@RequestMapping(path="patients")
@Tag(name = "Patients", description = "Endpoints for managing clinic patients")
public class PatientController {
    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    @Operation(
            summary = "Get patients",
            description = "Retrieves all patients, or filters by PESEL if the query parameter is provided."
    )
    @ApiResponse(responseCode = "200", description ="Successfully retrieved the list of patients")
    public List<PatientResponse> getPatients(
            @Parameter(description = "Optional 11-digit PESEL number to filter patients", example = "02310345613")
            @RequestParam(required=false) String pesel) {
        if(pesel != null)
            return patientService.getPatientByPesel(pesel).map(List::of).orElse(List.of());
        else
            return patientService.getPatients();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get patient details by ID",
            description = "Retrieves detailed information about a specific patient."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Patient found"),
            @ApiResponse(responseCode = "404", description = "Patient not found", content = @Content)
    })
    public PatientDetailsResponse getPatientDetailsById(
            @Parameter(description = "Unique ID of the patient", example = "1")
            @PathVariable int id) {
        return patientService.getPatientDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a new patient",
            description = "Registers a new patient in the clinic system."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Patient successfully created"
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or invalid PESEL number", content = @Content),
            @ApiResponse(responseCode = "409", description = "Patient with this pesel already exists", content = @Content)
    })
    public PatientResponse createPatient(@Valid @RequestBody CreatePatientRequest req) {
        return patientService.createPatient(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a patient",
            description = "Deletes an existing patient by their ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Patient successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Patient not found", content = @Content)
    })
    public void deletePatient(
            @Parameter(description = "Unique ID of the patient to delete", example = "1")
            @PathVariable int id) {
        patientService.deletePatient(id);
    }
}
