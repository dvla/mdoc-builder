package uk.gov.dvla.mwc.documents.builders;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.dvla.mwc.cbor.objects.DrivingPrivilege;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.exceptions.ValidationException;

class GBDrivingLicenceV1BuilderTest {

    @Test
    @DisplayName("setProvisionalDrivingPrivileges adds provisional driving privileges to the document")
    void setProvisionalDrivingPrivileges_validValue_addsProvisionalDrivingPrivileges() {
        // Arrange
        GBDrivingLicenceV1Builder builder = Mockito.spy(new GBDrivingLicenceV1Builder());
        LocalDate issueDate = LocalDate.parse("2020-01-01");
        LocalDate expiryDate = LocalDate.parse("2030-01-01");
        DrivingPrivilege[] privileges = new DrivingPrivilege[]{
                new DrivingPrivilege("B", issueDate, expiryDate)
        };

        // Act
        GBDrivingLicenceV1Builder result = builder.setProvisionalDrivingPrivileges(privileges);

        // Assert
        assertNotNull(result);
        assertSame(builder, result); // Builder pattern returns the same builder instance
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1.GB", "provisional_driving_privileges",
                privileges);
    }

    @Test
    @DisplayName("setProvisionalDrivingPrivileges marks driving privileges as filled")
    void setProvisionalDrivingPrivileges_validValue_markDrivingPrivilegesFilled() {
        // Arrange
        GBDrivingLicenceV1Builder builder = new GBDrivingLicenceV1Builder();
        LocalDate issueDate = LocalDate.parse("2020-01-01");
        LocalDate expiryDate = LocalDate.parse("2030-01-01");
        DrivingPrivilege[] privileges = new DrivingPrivilege[]{
                new DrivingPrivilege("B", issueDate, expiryDate)
        };

        // Act & Assert
        // Ensure it definitely contains the message normally
        ValidationException exception = assertThrows(ValidationException.class, builder::build);
        assertTrue(exception.getMessage().contains("driving_privileges"));

        GBDrivingLicenceV1Builder result = builder.setProvisionalDrivingPrivileges(privileges);

        // Ensure after setting provisionalDrivingPrivileges it no longer contains the message
        ValidationException exception2 = assertThrows(ValidationException.class, result::build);
        assertFalse(exception2.getMessage().contains("driving_privileges"));
    }

    @Test
    @DisplayName("setTitle adds title to the document")
    void setTitle_validValue_addsTitle() {
        // Arrange
        GBDrivingLicenceV1Builder builder = Mockito.spy(new GBDrivingLicenceV1Builder());
        String title = "Dr";

        // Act
        GBDrivingLicenceV1Builder result = builder.setTitle(title);

        // Assert
        assertNotNull(result);
        assertSame(builder, result); // Builder pattern returns the same builder instance
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1.GB", "title", title);
    }

    @Test
    @DisplayName("setWelshLicence adds welsh licence flag to the document")
    void setWelshLicence_validValue_addsWelshLicence() {
        // Arrange
        GBDrivingLicenceV1Builder builder = Mockito.spy(new GBDrivingLicenceV1Builder());
        boolean isWelshLicence = true;

        // Act
        GBDrivingLicenceV1Builder result = builder.setWelshLicence(isWelshLicence);

        // Assert
        assertNotNull(result);
        assertSame(builder, result); // Builder pattern returns the same builder instance
        Mockito.verify(builder).addIssuerSignedItem("org.iso.18013.5.1.GB", "welsh_licence", isWelshLicence);
    }

    @Test
    @DisplayName("build creates a GBDrivingLicenceV1 when all mandatory fields are provided")
    void build_allMandatoryFieldsProvided_createsGBDrivingLicenceV1() throws ValidationException {
        // Arrange
        GBDrivingLicenceV1Builder builder = Mockito.spy(new GBDrivingLicenceV1Builder());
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

        // Add GB-specific fields
        builder.setTitle("Mr")
                .setWelshLicence(false);

        // Act
        Document result = builder.build();

        // Assert
        assertNotNull(result);
        assertEquals("org.iso.18013.5.1.mDL", result.getDocType());

        // Verify that validateMandatoryFields and populateDigests were called
        Mockito.verify(builder).validateMandatoryFields();
        Mockito.verify(builder).populateDigests();
    }
}
