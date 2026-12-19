package pl.edu.agh.to.clinic.shift.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.clinic.doctor.dtos.DoctorResponse;
import pl.edu.agh.to.clinic.shift.Shift;

import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Shift details for office details endpoint, without office details")
public record OfficeShiftResponse(
    @Schema(description = "Unique database identifier of the shift", example = "1")
    int id,

    @Schema(description = "Doctor assigned to this shift")
    DoctorResponse doctor,

    @Schema(description = "Day on which the shift takes place", example = "2026-12-19")
    LocalDate date,

    @Schema(description = "Time at which the shift begins", type = "string", example = "08:00")
    LocalTime startTime,

    @Schema(description = "Time at which the shift ends", type = "string", example = "12:00")
    LocalTime endTime

) {
    public static OfficeShiftResponse from(Shift shift) {
        return new OfficeShiftResponse(
                shift.getId(),
                DoctorResponse.from(shift.getDoctor()),
                shift.getDate(),
                shift.getStartTime(),
                shift.getEndTime()
        );
    }
}