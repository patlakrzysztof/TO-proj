package pl.edu.agh.to.clinic.office.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.clinic.office.Office;
import pl.edu.agh.to.clinic.shift.Shift;
import pl.edu.agh.to.clinic.shift.dtos.ShiftDetailsResponse;

import java.util.List;

@Schema(description = "Detailed office information")
public record OfficeDetailsResponse(
        @Schema(description = "Unique database identifier of the office", example = "1")
        int id,

        @Schema(description = "Identification number of the office", example = "0-1")
        String number,

        @Schema(description = "Office's shifts")
        List<ShiftDetailsResponse> shifts

){
    public static OfficeDetailsResponse from(Office office) {
        return new OfficeDetailsResponse(
                office.getId(),
                office.getNumber(),
                office.getShifts().stream().map(ShiftDetailsResponse::from).toList()
        );
    }
}
