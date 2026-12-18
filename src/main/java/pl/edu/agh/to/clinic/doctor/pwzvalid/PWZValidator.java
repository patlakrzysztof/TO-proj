package pl.edu.agh.to.clinic.doctor.pwzvalid;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PWZValidator implements ConstraintValidator<PWZ, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        if (value == null) {
            return true;
        }

        // number must be exact 7 chars long and cannot start with 0
        if (!value.matches("^[1-9]\\d{6}$")) {
            return false;
        }

        int controlDigit = Character.getNumericValue(value.charAt(0));
        int sum = 0;

        // digits on indexes 1 to 6 multiply by weights 1 to 6
        for (int i = 1; i <= 6; i++) {
            int digit = Character.getNumericValue(value.charAt(i));
            sum += digit * i;
        }

        int expectedControlDigit = sum % 11;

        // when the output is 10, number is invalid
        return expectedControlDigit == controlDigit;
    }
}

