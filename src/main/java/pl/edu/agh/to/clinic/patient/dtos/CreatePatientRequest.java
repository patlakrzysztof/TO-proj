package pl.edu.agh.to.clinic.patient.dtos;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.pl.PESEL;

@Schema(description = "Request payload for registering a new patient")
public record CreatePatientRequest(
        @Schema(description = "Patient's first name", example = "Jan")
        @NotBlank(message="First name is required")
        String firstName,

        @Schema(description = "Patient's last name", example = "Kowalski")
        @NotBlank(message = "Last name is required")
        String lastName,

        @Schema(description = "11-digit Polish PESEL identification number", example = "90010112345")
        @NotBlank(message="Pesel is required")
        @PESEL(message = "Invalid PESEL number")
        String pesel
) {

}
