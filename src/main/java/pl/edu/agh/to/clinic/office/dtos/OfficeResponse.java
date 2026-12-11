package pl.edu.agh.to.clinic.office.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.clinic.office.Office;

@Schema(description = "Generic office information")
public record OfficeResponse(
        @Schema(description = "Office's id", example = "1")
        int id,

        @Schema(description = "Identification number of the office", example = "0-1")
        String number
) {
    public static OfficeResponse from(Office office) {
        return new OfficeResponse(
                office.getId(),
                office.getNumber()
        );
    }
}
