package pl.edu.agh.to.clinic.doctor.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.doctor.Specialization;

@Schema(description = "Generic doctor information")
public record DoctorResponse(
        @Schema(description = "Doctor's id", example = "1")
        int id,

        @Schema(description = "Doctor's first name", example = "Jan")
        String firstName,

        @Schema(description = "Doctor's last name", example = "Brzowski")
        String lastName,

        @Schema(description = "Doctor's specialization", example = "SURGEON")
        Specialization specialization
) {
    public static DoctorResponse from(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getSpecialization()
        );
    }
}