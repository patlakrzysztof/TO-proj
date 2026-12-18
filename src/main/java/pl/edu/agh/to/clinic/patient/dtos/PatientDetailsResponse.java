package pl.edu.agh.to.clinic.patient.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.clinic.patient.Patient;

import java.time.LocalDate;
import java.time.Period;

@Schema(description = "Detailed patient information including data decoded from PESEL")
public record PatientDetailsResponse(
        @Schema(description = "Unique database identifier of the patient", example = "1")
        int id,

        @Schema(description = "Patient's first name", example = "Adam")
        String firstName,

        @Schema(description = "Patient's last name", example = "Blasinski")
        String lastName,

        @Schema(description = "11-digit Polish PESEL identification number", example = "02310345613")
        String pesel,

        @Schema(description = "Date of birth extracted from PESEL", example = "2002-11-03")
        LocalDate birthDate,

        @Schema(description = "Calculated age in years", example = "23")
        int age,

        @Schema(description = "Gender extracted from PESEL", allowableValues = {"MALE", "FEMALE"}, example = "MALE")
        String gender
){
    public static PatientDetailsResponse from(Patient patient) {
        LocalDate birthDate = extractBirthDate(patient.getPesel());
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        String gender = extractGender(patient.getPesel());

        return new PatientDetailsResponse(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getPesel(),
                birthDate,
                age,
                gender
        );
    }

    private static LocalDate extractBirthDate(String pesel) {
        int year = Integer.parseInt(pesel.substring(0, 2));
        int month = Integer.parseInt(pesel.substring(2, 4));
        int day = Integer.parseInt(pesel.substring(4, 6));

        int century;
        if (month >= 81 && month <= 92) {
            century = 1800;
            month -= 80;
        } else if (month >= 1 && month <= 12) {
            century = 1900;
        } else if (month >= 21 && month <= 32) {
            century = 2000;
            month -= 20;
        } else if (month >= 41 && month <= 52) {
            century = 2100;
            month -= 40;
        } else if (month >= 61 && month <= 72) {
            century = 2200;
            month -= 60;
        } else {
            throw new IllegalArgumentException("Invalid month encoding in PESEL: " + pesel);
        }

        return LocalDate.of(century + year, month, day);
    }

    private static String extractGender(String pesel) {
        int genderDigit = Character.getNumericValue(pesel.charAt(9));
        return (genderDigit % 2 == 0) ? "FEMALE" : "MALE";
    }
}
