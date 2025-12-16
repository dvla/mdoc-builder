package uk.gov.dvla.mwc.documents.builders;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.dvla.mwc.cbor.PassportMatches;
import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.exceptions.ValidationException;
import uk.gov.dvla.mwc.mdoc.MDoc;
import uk.gov.dvla.mwc.parser.MdocParser;

class PassportV1BuilderTest {
    @Test
    @DisplayName("build throws ValidationException when mandatory fields are missing")
    void build_missingMandatoryFields_throwsValidationException() {
        // Arrange
        PassportV1Builder builder = new PassportV1Builder();

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, builder::build);
        assertTrue(exception.getMessage().contains("Missing mandatory fields"));
    }

    @Test
    @DisplayName("setIssuerKey sets the key correctly")
    void setIssuerKey_validKey_setsKey() throws IOException {
        // Arrange
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");

        byte[] portrait = Files.readAllBytes(Paths.get("src/test/resources/jfif_portrait.jpg"));
        byte[] signature = Files.readAllBytes(Paths.get("src/test/resources/signature.png"));
        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);

        LocalDate date = LocalDate.now();
        String[] observations = {"Also known as Jon"};

        Document builder = new PassportV1Builder()
                .setPassportNumber("123456789")
                .setDateOfIssue(date)
                .setDateOfExpiry(date.plusDays(1))
                .setTitle("Mr")
                .setFamilyName("Johnson")
                .setGivenName("John")
                .setDateOfBirth(LocalDate.parse("1980-01-01"))
                .setGender("Male")
                .setCountryOfBirth("Wales")
                .setPortrait(portrait)
                .setSignature(signature)
                .setObservations(observations)
                .setMatches(new PassportMatches(true, false, false, true))
                .setCancellationReason("Damaged")
                .build();

        // Act
        byte[] mDoc = MDoc.builder()
                .setDocument(builder)
                .setValidForDays(1)
                .setIssuerKey(keyCert)
                .build();

        // Assert
        assertNotNull(mDoc);
        MdocParser parser = MdocParser.parse(mDoc);
        assertEquals("123456789", parser.findValueByKey("passport_number"));
        assertEquals(date, parser.findValueByKey("date_of_issue"));
        assertEquals(date.plusDays(1), parser.findValueByKey("date_of_expiry"));
        assertEquals("Mr", parser.findValueByKey("title"));
        assertEquals("Johnson", parser.findValueByKey("family_name"));
        assertEquals("John", parser.findValueByKey("given_name"));
        assertEquals(LocalDate.parse("1980-01-01"), parser.findValueByKey("date_of_birth"));
        assertEquals("Male", parser.findValueByKey("gender"));
        assertArrayEquals(portrait, (byte[]) parser.findValueByKey("portrait"));
        assertArrayEquals(signature, (byte[]) parser.findValueByKey("signature"));
        assertArrayEquals(observations, (String[]) parser.findValueByKey("observations"));
        Map<String, Boolean> matches = (Map<String, Boolean>) parser.findValueByKey("passport_matches");
        assertEquals(true, matches.get("ons_match"));
        assertEquals(false, matches.get("stop_match"));
        assertEquals(false, matches.get("in_progress_match"));
        assertEquals(true, matches.get("recently_completed_match"));
        assertEquals("Damaged", parser.findValueByKey("cancellation_reason"));
    }

    static Stream<Arguments> birthDateTestCases() {
        return Stream.of(
                // Display name, years, days adjustment, age_over_18, age_over_21, age_over_25
                Arguments.of(
                        "setBirthDate correctly calculates age_over_18 for someone exactly 18",
                        -18, 0, true, false, false
                ),
                Arguments.of(
                        "setBirthDate correctly calculates age_over_18 for someone under 18",
                        -17, -364, false, false, false
                ),
                Arguments.of(
                        "setBirthDate correctly calculates age_over_21 for someone exactly 21",
                        -21, 0, true, true, false
                ),
                Arguments.of(
                        "setBirthDate correctly calculates age_over_25 for someone exactly 25",
                        -25, 0, true, true, true
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("birthDateTestCases")
    void testBirthDateAgeCalculations(String displayName, int years, int days,
                                      boolean ageOver18, boolean ageOver21, boolean ageOver25) {
        // Arrange
        DrivingLicenceV1Builder builder = Mockito.spy(new DrivingLicenceV1Builder());

        // Create a date with the specified age
        LocalDate birthDate = LocalDate.now(ZoneOffset.UTC).plusYears(years).plusDays(days);

        // Act
        builder.setBirthDate(birthDate);

        // Assert - Verify that addIssuerSignedItem was called with the correct parameters
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1", "birth_date", birthDate);
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1", "age_over_18", ageOver18);
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1", "age_over_21", ageOver21);
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1", "age_over_25", ageOver25);
    }
}
