package pl.edu.agh.to.clinic.shift.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pl.edu.agh.to.clinic.doctor.Doctor;
import pl.edu.agh.to.clinic.office.Office;

import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Request payload for registering a new shift")
public record CreateShiftRequest (
        @Schema(description = "Id of the doctor assigned to the shift", example = "1")
        @NotNull(message = "Doctor id is required")
        Integer doctorId,

        @Schema(description = "Id of the office in which the shift takes place", example = "1")
        @NotNull(message = "Office id is required")
        Integer officeId,

        @Schema(description = "Day on which the shift takes place", example = "2026-12-19")
        @NotNull(message = "Date is required")
        LocalDate date,

        @Schema(description = "Time at which the shift begins", type = "string", example = "08:00")
        @NotNull(message = "Start time is required")
        LocalTime startTime,

        @Schema(description = "Time at which the shift ends", type = "string", example = "12:00")
        @NotNull(message = "End time is required")
        LocalTime endTime
) {

}
