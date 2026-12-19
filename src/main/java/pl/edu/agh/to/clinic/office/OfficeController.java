package pl.edu.agh.to.clinic.office;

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
import pl.edu.agh.to.clinic.office.dtos.CreateOfficeRequest;
import pl.edu.agh.to.clinic.office.dtos.OfficeDetailsResponse;
import pl.edu.agh.to.clinic.office.dtos.OfficeResponse;

import java.util.List;

@RestController
@RequestMapping(path="offices")
@Tag(name = "Offices", description = "Endpoints for managing clinic offices")
public class OfficeController {
    private final OfficeService officeService;

    public OfficeController(OfficeService officeService) {
        this.officeService = officeService;
    }

    @GetMapping
    @Operation(
            summary = "Get offices",
            description = "Retrieves all offices, or filters by its number if the query parameter is provided."
    )
    @ApiResponse(responseCode = "200", description ="Successfully retrieved the list of offices")
    public List<OfficeResponse> getOffices(
            @Parameter(description = "Optional office number to filter offices", example = "0-1")
            @RequestParam(required=false) String number) {
        if(number != null)
            return officeService.getOfficesByNumber(number).map(List::of).orElse(List.of());
        else
            return officeService.getOffices();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get office details by ID",
            description = "Retrieves detailed information about a specific office."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Office found"),
            @ApiResponse(responseCode = "404", description = "Office not found", content = @Content)
    })
    public OfficeDetailsResponse getOfficeDetailsById(
            @Parameter(description = "Unique ID of the office", example = "1")
            @PathVariable int id) {
        return officeService.getOfficeDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Office not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a new office",
            description = "Registers a new office in the clinic system."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Office successfully created",
                    content = @Content
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or invalid office number", content = @Content),
            @ApiResponse(responseCode = "409", description = "Office with this number already exists", content = @Content)
    })
    public OfficeResponse createOffice(@Valid @RequestBody CreateOfficeRequest req) {
        return officeService.createOffice(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete an office",
            description = "Deletes an existing office by their ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Office successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Office not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Office has assigned shifts and cannot be deleted", content = @Content)
    })
    public void deleteOffice(
            @Parameter(description = "Unique ID of the office to delete", example = "1")
            @PathVariable int id) {
        officeService.deleteOffice(id);
    }
}
