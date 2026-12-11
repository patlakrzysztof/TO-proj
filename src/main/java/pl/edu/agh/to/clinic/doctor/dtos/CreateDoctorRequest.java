package pl.edu.agh.to.clinic.doctor.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pl.edu.agh.to.clinic.doctor.Specialization;
import pl.edu.agh.to.clinic.doctor.pwzvalid.PWZ;

@Schema(description = "Request payload for registering a new doctor")
public record CreateDoctorRequest(
        @Schema(description = "Doctor's first name", example = "Jan")
        @NotBlank(message="First name is required")
        String firstName,

        @Schema(description = "Doctor's last name", example = "Kowalski")
        @NotBlank(message = "Last name is required")
        String lastName,

        @Schema(description = "7-digit Polish PWZ number (cannot start with 0)", example = "5425740")
        @NotBlank(message="PWZ number is required")
        @PWZ
        String pwz,

        @Schema(description = "Doctor's specialization", example = "SURGEON")
        @NotNull(message = "Specialization is required")
        Specialization specialization
) {

}

