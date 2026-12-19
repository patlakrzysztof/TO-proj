package pl.edu.agh.to.clinic.shift;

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
import pl.edu.agh.to.clinic.shift.dtos.CreateShiftRequest;
import pl.edu.agh.to.clinic.shift.dtos.ShiftDetailsResponse;

import java.util.List;

@RestController
@RequestMapping(path="shifts")
@Tag(name = "Shifts", description = "Endpoints for managing shifts")
public class ShiftController {
    private final ShiftService shiftService;

    public ShiftController(ShiftService shiftService) {
        this.shiftService = shiftService;
    }


    @GetMapping
    @Operation(
            summary = "Get shifts",
            description = "Retrieves all shifts."
    )
    @ApiResponse(responseCode = "200", description ="Successfully retrieved the list of shifts")
    public List<ShiftDetailsResponse> getShifts() {
        return shiftService.getShifts();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get shift details",
            description = "Retrieves detailed information about a specific shift."
    )
    @ApiResponse(responseCode = "200", description ="Successfully retrieved shift's details")
    @ApiResponse(responseCode = "404", description = "Shift not found", content = @Content)
    public ShiftDetailsResponse getShiftDetailed(
            @Parameter(description = "Unique ID of the shift", example = "1")
            @PathVariable int id ) {

        return shiftService.getShiftDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a new shift",
            description = "Registers a new shift in the clinic system."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Shift successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or start time is not before end time", content = @Content),
            @ApiResponse(responseCode = "404", description = "Doctor or office not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Doctor or office already has an overlapping shift", content = @Content)
    })
    public ShiftDetailsResponse createShift(@Valid @RequestBody CreateShiftRequest req) {
        return shiftService.createShift(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a shift",
            description = "Deletes an existing shift by its ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Shift successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Shift not found", content = @Content)
    })
    public void deleteShift(
            @Parameter(description = "Unique ID of the shift to delete", example = "1")
            @PathVariable int id) {
        shiftService.deleteShift(id);
    }
}
