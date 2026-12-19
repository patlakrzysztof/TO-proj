package pl.edu.agh.to.clinic.doctor.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.doctor.Specialization;
import pl.edu.agh.to.clinic.shift.dtos.ShiftDetailsResponse;

import java.util.List;


@Schema(description = "Detailed doctor information")
public record DoctorDetailsResponse(
        @Schema(description = "Unique database identifier of the doctor", example = "1")
        int id,

        @Schema(description = "Doctor's first name", example = "Patryk")
        String firstName,

        @Schema(description = "Doctor's last name", example = "Pochwalony")
        String lastName,

        @Schema(description = "7-digit Polish PWZ number", example = "5425740")
        String pwz,

        @Schema(description = "Doctor's specialization", example = "PSYCHIATRIST")
        Specialization specialization,

        @Schema(description = "Doctor's shifts")
        List<ShiftDetailsResponse> shifts
){
    public static DoctorDetailsResponse from(Doctor doctor) {

        return new DoctorDetailsResponse(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getPwz(),
                doctor.getSpecialization(),
                doctor.getShifts().stream().map(ShiftDetailsResponse::from).toList()
        );
    }
}
