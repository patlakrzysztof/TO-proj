package pl.edu.agh.to.clinic.patient.dtos;


import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.pl.PESEL;

public record CreatePatientRequest(
        @NotBlank(message="First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message="Pesel is required")
        @PESEL(message = "Invalid PESEL number")
        String pesel
) {

}
