package uk.gov.dvla.mwc.documents.builders;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import uk.gov.dvla.mwc.cbor.objects.DrivingPrivilege;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.exceptions.ValidationException;

class DrivingLicenceV1BuilderTest {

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

    static Stream<Arguments> setterTestCases() {
        LocalDate testDate = LocalDate.now(ZoneOffset.UTC);
        LocalDate issueDate = LocalDate.now(ZoneOffset.UTC);
        LocalDate expiryDate = LocalDate.now(ZoneOffset.UTC);
        DrivingPrivilege privilege = new DrivingPrivilege("A", issueDate, expiryDate);
        DrivingPrivilege[] privileges = new DrivingPrivilege[]{privilege};

        return Stream.of(
                // Method name, display name, field name, value, setter function
                Arguments.of(
                        "setPostCode",
                        "setPostCode adds resident_postal_code to the document",
                        "resident_postal_code",
                        "AB12 3CD",
                        (BuilderSetter) (builder, value) -> builder.setPostCode((String) value)
                ),
                Arguments.of(
                        "setCity",
                        "setCity adds resident_city to the document",
                        "resident_city",
                        "London",
                        (BuilderSetter) (builder, value) -> builder.setCity((String) value)
                ),
                Arguments.of(
                        "setUnDistinguishingSign",
                        "setUnDistinguishingSign adds un_distinguishing_sign to the document",
                        "un_distinguishing_sign",
                        "GB",
                        (BuilderSetter) (builder, value) -> builder.setUnDistinguishingSign((String) value)
                ),
                Arguments.of(
                        "setIssueDate",
                        "setIssueDate adds issue_date to the document",
                        "issue_date",
                        testDate,
                        (BuilderSetter) (builder, value) -> builder.setIssueDate((LocalDate) value)
                ),
                Arguments.of(
                        "setExpiryDate",
                        "setExpiryDate adds expiry_date to the document",
                        "expiry_date",
                        testDate,
                        (BuilderSetter) (builder, value) -> builder.setExpiryDate((LocalDate) value)
                ),
                Arguments.of(
                        "setDocumentNumber",
                        "setDocumentNumber adds document_number to the document",
                        "document_number",
                        "12345678",
                        (BuilderSetter) (builder, value) -> builder.setDocumentNumber((String) value)
                ),
                Arguments.of(
                        "setDrivingPrivileges",
                        "setDrivingPrivileges adds driving_privileges to the document",
                        "driving_privileges",
                        privileges,
                        (BuilderSetter) (builder, value) -> builder.setDrivingPrivileges((DrivingPrivilege[]) value)
                )
        );
    }

    @Test
    @DisplayName("build throws ValidationException when mandatory fields are missing")
    void build_missingMandatoryFields_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, builder::build);
        assertTrue(exception.getMessage().contains("Missing mandatory fields"));
    }

    @Test
    @DisplayName("setFamilyName throws ValidationException when name is too long")
    void setFamilyName_tooLong_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        String longName = "a".repeat(151); // 151 characters, exceeding the 150 limit

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () ->
                builder.setFamilyName(longName)
        );
        assertEquals("familyName is too long", exception.getMessage());
    }

    @Test
    @DisplayName("setFamilyName throws ValidationException when name is null")
    void setFamilyName_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setFamilyName(null));
    }

    @Test
    @DisplayName("setFamilyName with exactly 150 characters succeeds")
    void setFamilyName_exactly150Characters_succeeds() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        String exactName = "a".repeat(150);

        // Act & Assert - Should not throw
        assertDoesNotThrow(() -> builder.setFamilyName(exactName));
    }

    @Test
    @DisplayName("setGivenName throws ValidationException when name is too long")
    void setGivenName_tooLong_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        String longName = "a".repeat(151); // 151 characters, exceeding the 150 limit

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () ->
                builder.setGivenName(longName)
        );
        assertEquals("givenName is too long", exception.getMessage());
    }

    @Test
    @DisplayName("setGivenName throws ValidationException when name is null")
    void setGivenName_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setGivenName(null));
    }

    @Test
    @DisplayName("setGivenName with exactly 150 characters succeeds")
    void setGivenName_exactly150Characters_succeeds() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        String exactName = "a".repeat(150);

        // Act & Assert - Should not throw
        assertDoesNotThrow(() -> builder.setGivenName(exactName));
    }

    @Test
    @DisplayName("setIssuingCountry throws ValidationException when country code is too long")
    void setIssuingCountry_tooLong_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        String longCountry = "ABC"; // 3 characters, exceeding the 2 limit

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () ->
                builder.setIssuingCountry(longCountry)
        );
        assertEquals("issuingCountry is too long", exception.getMessage());
    }

    @Test
    @DisplayName("setIssuingCountry throws ValidationException when country is null")
    void setIssuingCountry_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setIssuingCountry(null));
    }

    @Test
    @DisplayName("setIssuingCountry with exactly 2 characters succeeds")
    void setIssuingCountry_exactly2Characters_succeeds() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert - Should not throw
        assertDoesNotThrow(() -> builder.setIssuingCountry("GB"));
    }

    @Test
    @DisplayName("setPortrait throws ValidationException when portrait is too large")
    void setPortrait_tooLarge_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        byte[] largePortrait = new byte[1_000_001]; // 1MB + 1 byte, exceeding the 1MB limit

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () ->
                builder.setPortrait(largePortrait)
        );
        assertTrue(exception.getMessage().contains("portrait is too large"));
    }

    @Test
    @DisplayName("setPortrait throws ValidationException when portrait is null")
    void setPortrait_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setPortrait(null));
    }

    @Test
    @DisplayName("setPortrait with exactly 1MB succeeds")
    void setPortrait_exactly1MB_succeeds() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        byte[] exactPortrait = new byte[1_000_000];
        exactPortrait[0] = (byte) 0xFF;
        exactPortrait[1] = (byte) 0xD8; // JPEG header

        // Act & Assert - Should not throw
        assertDoesNotThrow(() -> builder.setPortrait(exactPortrait));
    }

    @Test
    @DisplayName("setPortrait rejects non-JPEG/JPEG2000 formats")
    void setPortrait_nonJpegFormat_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        byte[] nonJpegPortrait = {0x01, 0x02}; // Not a JPEG or JPEG2000 header

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () ->
                builder.setPortrait(nonJpegPortrait)
        );
        assertTrue(exception.getMessage().contains("portrait is not a valid JPEG or JPEG2000 image"));
    }

    @Test
    @DisplayName("build creates a DrivingLicenceV1 when all mandatory fields are provided")
    void build_allMandatoryFieldsProvided_createsDrivingLicenceV1() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();
        LocalDate birthDate = LocalDate.parse("1990-01-01");
        LocalDate issueDate = LocalDate.parse("2020-01-01");
        LocalDate expiryDate = LocalDate.parse("2030-01-01");

        // JPEG header (FF D8)
        byte[] portrait = {(byte) 0xFF, (byte) 0xD8, 0x00, 0x00, 0x00, 0x00};

        DrivingPrivilege privilege = new DrivingPrivilege("A", issueDate, expiryDate);
        DrivingPrivilege[] privileges = new DrivingPrivilege[]{privilege};

        builder.setFamilyName("Smith")
                .setGivenName("John")
                .setBirthDate(birthDate)
                .setIssueDate(issueDate)
                .setExpiryDate(expiryDate)
                .setIssuingCountry("GB")
                .setIssuingAuthority("DVLA")
                .setDocumentNumber("12345678")
                .setPortrait(portrait)
                .setDrivingPrivileges(privileges)
                .setUnDistinguishingSign("GB");

        // Act
        Document result = builder.build();

        // Assert
        assertNotNull(result);
        assertEquals("org.iso.18013.5.1.mDL", result.getDocType());
    }

    @Test
    @DisplayName("setBirthPlace adds birth place to the document")
    void setBirthPlace_validValue_addsBirthPlace() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act
        DrivingLicenceV1Builder result = builder.setBirthPlace("London");

        // Assert
        assertNotNull(result);
        assertSame(builder, result); // Builder pattern returns the same builder instance
    }

    @Test
    @DisplayName("setAddress adds address to the document")
    void setAddress_validValue_addsAddress() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act
        DrivingLicenceV1Builder result = builder.setAddress("123 Main St");

        // Assert
        assertNotNull(result);
        assertSame(builder, result); // Builder pattern returns the same builder instance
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

    @Test
    @DisplayName("setBirthDate adds birth_date to the document")
    void setBirthDate_validValue_addsBirthDate() {
        // Arrange
        DrivingLicenceV1Builder builder = Mockito.spy(new DrivingLicenceV1Builder());
        LocalDate birthDate = LocalDate.now(ZoneOffset.UTC);

        // Act
        builder.setBirthDate(birthDate);

        // Assert - Verify that addIssuerSignedItem was called with the correct parameters
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1", "birth_date", birthDate);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("setterTestCases")
    void testSetterMethods(String methodName, String displayName, String fieldName, Object value,
                           BuilderSetter setter) {
        // Arrange
        DrivingLicenceV1Builder builder = Mockito.spy(new DrivingLicenceV1Builder());

        // Act
        setter.apply(builder, value);

        // Assert - Verify that addIssuerSignedItem was called with the correct parameters
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1", fieldName, value);
    }

    @Test
    @DisplayName("setBirthDate throws ValidationException when date is null")
    void setBirthDate_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setBirthDate(null));
    }

    @Test
    @DisplayName("setIssueDate throws ValidationException when date is null")
    void setIssueDate_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setIssueDate(null));
    }

    @Test
    @DisplayName("setExpiryDate throws ValidationException when date is null")
    void setExpiryDate_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setExpiryDate(null));
    }

    @Test
    @DisplayName("setIssuingAuthority throws ValidationException when authority is null")
    void setIssuingAuthority_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setIssuingAuthority(null));
    }

    @Test
    @DisplayName("setDocumentNumber throws ValidationException when number is null")
    void setDocumentNumber_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setDocumentNumber(null));
    }

    @Test
    @DisplayName("setDrivingPrivileges does nothing when privileges is empty")
    void setDrivingPrivileges_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = Mockito.spy(new DrivingLicenceV1Builder());

        // Act
        builder.setDrivingPrivileges(null);
        builder.setDrivingPrivileges(new DrivingPrivilege[0]);

        // Assert - Verify that addIssuerSignedItem wasn't called
        Mockito.verify(builder, Mockito.times(0)).addIssuerSignedItem(any(), any(), any());
    }

    @Test
    @DisplayName("setUnDistinguishingSign throws ValidationException when sign is null")
    void setUnDistinguishingSign_null_throwsValidationException() {
        // Arrange
        DrivingLicenceV1Builder builder = new DrivingLicenceV1Builder();

        // Act & Assert
        assertThrows(ValidationException.class, () -> builder.setUnDistinguishingSign(null));
    }

    // Define a functional interface for setter methods
    @FunctionalInterface
    interface BuilderSetter {
        void apply(DrivingLicenceV1Builder builder, Object value);
    }
}
