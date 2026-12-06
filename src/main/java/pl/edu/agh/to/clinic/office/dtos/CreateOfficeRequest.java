package pl.edu.agh.to.clinic.office.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload for registering a new office")
public record CreateOfficeRequest(
        @Schema(description = "Identification number of the office", example = "0-1")
        @NotBlank(message="Office number is required")
        String number
) {
    public CreateOfficeRequest {
        number = number == null ? null : number.strip();
    }
}
