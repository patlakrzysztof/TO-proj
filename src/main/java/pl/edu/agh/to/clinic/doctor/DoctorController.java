package pl.edu.agh.to.clinic.doctor;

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
import pl.edu.agh.to.clinic.doctor.dtos.CreateDoctorRequest;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorDetailsResponse;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorResponse;


import java.util.List;

@RestController
@RequestMapping(path="doctors")
@Tag(name = "Doctors", description = "Endpoints for managing clinic doctors")
public class DoctorController {
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    @Operation(
            summary = "Get doctors",
            description = "Retrieves all doctors, or filters by PWZ number if the query parameter is provided."
    )
    @ApiResponse(responseCode = "200", description ="Successfully retrieved the list of doctors")
    public List<DoctorResponse> getDoctors(
            @Parameter(description = "Optional 7-digit PWZ number to filter doctors", example = "5425740")
            @RequestParam(required=false) String pwz) {
        if(pwz != null)
            return doctorService.getDoctorByPwz(pwz).map(List::of).orElse(List.of());
        else
            return doctorService.getDoctors();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get doctor details by ID",
            description = "Retrieves detailed information about a specific doctor."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor found"),
            @ApiResponse(responseCode = "404", description = "Doctor not found", content = @Content)
    })
    public DoctorDetailsResponse getDoctorDetailsById(
            @Parameter(description = "Unique ID of the doctor", example = "1")
            @PathVariable int id) {
        return doctorService.getDoctorDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a new doctor",
            description = "Registers a new doctor in the clinic system."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Doctor successfully created",
                    content = @Content
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or invalid PWZ number", content = @Content),
            @ApiResponse(responseCode = "409", description = "Doctor with this PWZ number already exists", content = @Content)
    })
    public DoctorResponse createDoctor(@Valid @RequestBody CreateDoctorRequest req) {
        return doctorService.createDoctor(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a doctor",
            description = "Deletes an existing doctor by their ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Doctor successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Doctor not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Doctor has assigned shifts and cannot be deleted", content = @Content)
    })
    public void deleteDoctor(
            @Parameter(description = "Unique ID of the doctor to delete", example = "1")
            @PathVariable int id) {
        doctorService.deleteDoctor(id);
    }
}
