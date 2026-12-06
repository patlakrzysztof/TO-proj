package pl.edu.agh.to.clinic.doctor.pwzvalid;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PWZValidatorTest {

    private PWZValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PWZValidator();
    }

    @ParameterizedTest
    @CsvSource({
            "4301371, true", // 3*1 + 0*2 + 1*3 + 3*4 + 7*5 + 1*6 = 59 % 11 = 4
            "1211113, true", // 2*1 + 1*2 + 1*3 + 1*4 + 1*5 + 3*6 = 34 % 11 = 1
            "9111123, false",  // 1*1 + 1*2 + 1*3 + 1*4 + 1*5 + 4*6 = 39 % 11 = 6 != 9
            "0000000, false"
    })
    void shouldValidatePwz(String pwz, boolean expected) {
        assertThat(validator.isValid(pwz, null)).isEqualTo(expected);
    }

    @Test
    void shouldReturnTrueWhenValueIsNull() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",          // pusty
            "123456",    // za krótki (6 cyfr)
            "12345678",  // za długi (8 cyfr)
            "0301371",   // zaczyna się od 0
            "430137a",   // litera w środku
            "430-371",   // znak specjalny
            "5301371",   // zła cyfra kontrolna (powinno być 4)
            "9000200"    // przypadek brzegowy: sum % 11 == 10 -> musi zwrócić false
    })
    void shouldReturnFalseForInvalidPwz(String invalidPwz) {
        assertThat(validator.isValid(invalidPwz, null)).isFalse();
    }
}