package pl.edu.agh.to.clinic.patient.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.clinic.patient.Patient;

@Schema(description = "Generic patient information")
public record PatientResponse(
        @Schema(description = "Patient's id", example = "1")
        int id,

        @Schema(description = "Patient's first name", example = "Jan")
        String firstName,

        @Schema(description = "Patient's last name", example = "Brzowski")
        String lastName,

        @Schema(description = "Patient's PESEL number", example = "02310345613")
        String pesel
) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getPesel()
        );
    }
}
