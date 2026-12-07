package pl.edu.agh.to.clinic.patient.dtos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.edu.agh.to.clinic.patient.Patient;

import java.time.LocalDate;
import java.time.Period;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PatientDetailsResponseTest {

    @Test
    void shouldMapPatientBornIn20thCenturyAndMale() {
        // given: 90010100181 -> 1990-01-01, 10. cyfra (indeks 9) = 8 -> FEMALE,
        // weźmy 90010100173 (cyfra = 7 -> MALE)
        Patient patient = new Patient("Jan", "Kowalski", "90010100173");

        PatientDetailsResponse response = PatientDetailsResponse.from(patient);

        LocalDate expectedBirthDate = LocalDate.of(1990, 1, 1);
        int expectedAge = Period.between(expectedBirthDate, LocalDate.now()).getYears();

        assertThat(response.firstName()).isEqualTo("Jan");
        assertThat(response.lastName()).isEqualTo("Kowalski");
        assertThat(response.birthDate()).isEqualTo(expectedBirthDate);
        assertThat(response.age()).isEqualTo(expectedAge);
        assertThat(response.gender()).isEqualTo("MALE");
    }

    @ParameterizedTest
    @CsvSource({
            "85850500122, 1885-05-05, FEMALE", // XIX wiek (miesiąc + 80), 10. cyfra = 2 (parzysta)
            "90010100181, 1990-01-01, FEMALE", // XX wiek (miesiąc 01..12), 10. cyfra = 8 (parzysta)
            "03310345610, 2003-11-03, MALE",   // XXI wiek (miesiąc + 20), 10. cyfra = 1 (nieparzysta)
            "15451200138, 2115-05-12, MALE",   // XXII wiek (miesiąc + 40), 10. cyfra = 3 (nieparzysta)
            "20681000145, 2220-08-10, FEMALE"  // XXIII wiek (miesiąc + 60), 10. cyfra = 4 (parzysta)
    })
    void shouldExtractBirthDateAndGenderForAllCenturies(String pesel, LocalDate expectedDate, String expectedGender) {
        Patient patient = new Patient("Anna", "Nowak", pesel);

        PatientDetailsResponse response = PatientDetailsResponse.from(patient);

        assertThat(response.birthDate()).isEqualTo(expectedDate);
        assertThat(response.gender()).isEqualTo(expectedGender);
    }

    @Test
    void shouldThrowExceptionWhenPeselHasInvalidMonthEncoding() {
        Patient patient = new Patient("Jan", "Błędny", "90130100111");

        assertThatThrownBy(() -> PatientDetailsResponse.from(patient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid month encoding");
    }
}