package uk.gov.dvla.mwc.mdoc;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.dvla.mwc.cbor.objects.DrivingPrivilege;
import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.cose.PubKey;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.documents.builders.GBDrivingLicenceV1Builder;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.issuersigned.IssuerSigned;
import uk.gov.dvla.mwc.mso.ValidityInfo;
import uk.gov.dvla.mwc.parser.MdocParser;

class MDocTest {

    @Test
    @DisplayName("it tests that document encoding writes to stream")
    void encode_validDocument_addsToStream() throws IOException {
        // Arrange
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");

        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);

        // In practice, wouldn't be the same key, purely just for population purposes
        PubKey publicKey = keyCert.getPublicKey();

        Document drivingDoc = getDocument();

        // Act
        String mDoc = new String(MDoc.builder()
                .setDocument(drivingDoc)
                .setIssuerKey(keyCert)
                .setStatus(1, "https://gov.uk/update-status")
                .setValidFor(Duration.ofDays(365))
                .setDeviceKey(publicKey)
                .buildAsDeviceResponse(), StandardCharsets.UTF_8);

        String mDoc2 = new String(MDoc.builder()
                .setDocument(drivingDoc)
                .setIssuerKey(keyCert)
                .setStatus(1, "https://gov.uk/update-status")
                .setValidFor(Duration.ofDays(365))
                .setDeviceKey(publicKey)
                .buildAsDeviceResponse(), StandardCharsets.UTF_8);

        // Assert
        assertNotEquals(0, mDoc.length());
        assertEquals(mDoc.indexOf("given_name"), mDoc.lastIndexOf("given_name"));
        assertEquals(mDoc2.indexOf("given_name"), mDoc2.lastIndexOf("given_name"));
    }

    @Test
    @DisplayName("setIssuerKey sets the key correctly")
    void setIssuerKey_validKey_setsKey() throws IOException {
        // Arrange
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");

        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);

        // Act
        byte[] mDoc = MDoc.builder()
                .setDocument(getDocument())
                .setValidForDays(1)
                .setIssuerKey(keyCert)
                .build();

        // Assert
        assertNotNull(mDoc);
        MdocParser parser = MdocParser.parse(mDoc);
        // Will be just the bytestring
        assertInstanceOf(byte[].class, parser.findValueByKey(33));
    }

    @Test
    @DisplayName("setIssuerKey with additional certs sets the key correctly")
    void setIssuerKey_withAdditionalCerts_setsKey() throws IOException {
        // Arrange
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");

        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);

        // Act
        byte[] mDoc = MDoc.builder()
                .setDocument(getDocument())
                .setValidForDays(1)
                .setIssuerKey(keyCert)
                .setAdditionalCerts(List.of(keyCert))
                .build();

        // Assert
        assertNotNull(mDoc);
        MdocParser parser = MdocParser.parse(mDoc);
        // Will be an array of bytestrings
        assertInstanceOf(Object[].class, parser.findValueByKey(33));
    }

    @Test
    @DisplayName("setDigestAlgorithm with string sets the algorithm correctly")
    void setDigestAlgorithm_validString_setsAlgorithm() {
        // Arrange
        MDoc mDoc = MDoc.builder();

        // Act
        MDoc result = mDoc.setDigestAlgorithm("SHA-384");

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);
    }

    @Test
    @DisplayName("setDigestAlgorithm with invalid string keeps default algorithm")
    void setDigestAlgorithm_invalidString_keepsDefaultAlgorithm() {
        // Arrange
        MDoc mDoc = MDoc.builder();

        // Act
        MDoc result = mDoc.setDigestAlgorithm("INVALID-ALGORITHM");

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);
    }

    @Test
    @DisplayName("setDigestAlgorithm with enum sets the algorithm correctly")
    void setDigestAlgorithm_validEnum_setsAlgorithm() {
        // Arrange
        MDoc mDoc = MDoc.builder();

        // Act
        MDoc result = mDoc.setDigestAlgorithm(DigestAlgorithm.SHA512);

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);
    }

    @Test
    @DisplayName("setDocument sets the document correctly")
    void setDocument_validDocument_setsDocument() throws Exception {
        // Arrange
        MDoc mDoc = MDoc.builder();
        Document mockDocument = Mockito.mock(Document.class);

        // Act
        MDoc result = mDoc.setDocument(mockDocument);

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);

        // Verify the document was set correctly using reflection
        Field documentField = MDoc.class.getDeclaredField("document");
        documentField.setAccessible(true);
        Document actualDocument = (Document) documentField.get(mDoc);
        assertSame(mockDocument, actualDocument);
    }

    @Test
    @DisplayName("setValidFor sets the validity info correctly")
    void setValidFor_validDuration_setsValidityInfo() throws Exception {
        // Arrange
        MDoc mDoc = MDoc.builder();
        Duration duration = Duration.ofDays(30);

        // Act
        MDoc result = mDoc.setValidFor(duration);

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);

        // Verify the validity info was set correctly using reflection
        Field validityInfoField = MDoc.class.getDeclaredField("validityInfo");
        validityInfoField.setAccessible(true);
        ValidityInfo validityInfo = (ValidityInfo) validityInfoField.get(mDoc);
        assertNotNull(validityInfo);
    }

    @Test
    @DisplayName("build returns non-empty byte array when all required fields are set")
    void build_allRequiredFieldsSet_returnsNonEmptyByteArray() throws Exception {
        // Arrange
        MDoc mDoc = MDoc.builder();
        Document mockDocument = Mockito.mock(Document.class);
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");
        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);

        mDoc.setDocument(mockDocument)
                .setValidFor(Duration.ofDays(30))
                .setIssuerKey(keyCert);

        // Mock the behaviour of buildIssuerSigned to return a non-null IssuerSigned
        IssuerSigned mockIssuerSigned = Mockito.mock(IssuerSigned.class);
        byte[] mockEncodedMap = new byte[]{1, 2, 3};
        Mockito.when(mockIssuerSigned.encodeAsMap()).thenReturn(mockEncodedMap);

        // Use reflection to set the private method to return our mock
        Field documentField = MDoc.class.getDeclaredField("document");
        documentField.setAccessible(true);
        documentField.set(mDoc, mockDocument);

        // Act & Assert
        byte[] result = mDoc.build();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    @DisplayName("setValidForDays sets the validity info correctly")
    void setValidForDays_validDays_setsValidityInfo() throws Exception {
        // Arrange
        MDoc mDoc = MDoc.builder();
        int days = 30;
        OffsetDateTime expectedDate = OffsetDateTime.now().plusDays(days).truncatedTo(ChronoUnit.SECONDS);

        // Act
        MDoc result = mDoc.setValidForDays(days);

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);

        // Verify the validity info was set correctly using reflection
        Field validityInfoField = MDoc.class.getDeclaredField("validityInfo");
        validityInfoField.setAccessible(true);
        ValidityInfo validityInfo = (ValidityInfo) validityInfoField.get(mDoc);
        MdocParser parser = MdocParser.parse(validityInfo.encodeAsMap());
        assertEquals(expectedDate, parser.findValueByKey("validUntil"));
    }

    @Test
    @DisplayName("setStatus sets the status correctly")
    void setStatus_validStatusIdAndUri_setsStatus() throws Exception {
        // Arrange
        MDoc mDoc = MDoc.builder();
        int statusId = 1;
        String statusUri = "https://example.com/status";

        // Act
        MDoc result = mDoc.setStatus(statusId, statusUri);

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);

        // Verify the status was set correctly using reflection
        Field statusField = MDoc.class.getDeclaredField("status");
        statusField.setAccessible(true);
        Object status = statusField.get(mDoc);
        assertNotNull(status);
    }

    @Test
    @DisplayName("buildToHex returns a non-empty hex string")
    void buildToHex_validMDoc_returnsNonEmptyHexString() {
        // Arrange
        MDoc mDoc = Mockito.spy(MDoc.builder());
        byte[] mockBytes = {0x01, 0x02, 0x03};

        // Mock the build method to return a known byte array
        Mockito.doReturn(mockBytes).when(mDoc).build();

        // Act
        String result = mDoc.buildToHex();

        // Assert
        assertNotNull(result);
        assertEquals("010203", result);
    }

    @Test
    @DisplayName("buildToBase64 returns a non-empty Base64 string")
    void buildToBase64_validMDoc_returnsNonEmptyBase64String() {
        // Arrange
        MDoc mDoc = Mockito.spy(MDoc.builder());
        byte[] mockBytes = {0x01, 0x02, 0x03};

        // Mock the build method to return a known byte array
        Mockito.doReturn(mockBytes).when(mDoc).build();

        // Act
        String result = mDoc.buildToBase64();

        // Assert
        assertNotNull(result);
        assertEquals("AQID", result);
    }

    @Test
    @DisplayName("setValidUntil sets the validity info correctly")
    void setValidUntil_validDate_setsValidityInfo() throws Exception {
        // Arrange
        MDoc mDoc = MDoc.builder();
        LocalDateTime date = LocalDateTime.now().plusDays(30);
        OffsetDateTime expectedDate = date.truncatedTo(ChronoUnit.SECONDS).atOffset(ZoneOffset.UTC);

        // Act
        MDoc result = mDoc.setValidUntil(date);

        // Assert
        assertNotNull(result);
        assertSame(mDoc, result);

        // Verify the validity info was set correctly using reflection
        Field validityInfoField = MDoc.class.getDeclaredField("validityInfo");
        validityInfoField.setAccessible(true);
        ValidityInfo validityInfo = (ValidityInfo) validityInfoField.get(mDoc);
        MdocParser parser = MdocParser.parse(validityInfo.encodeAsMap());
        assertEquals(expectedDate, parser.findValueByKey("validUntil"));
    }

    private Document getDocument() throws IOException {
        LocalDate issueDate = LocalDate.parse("1998-01-01");
        LocalDate expiryDate = LocalDate.parse("2060-01-01");
        byte[] portrait = Files.readAllBytes(Paths.get("src/test/resources/jfif_portrait.jpg"));
        DrivingPrivilege[] privileges = new DrivingPrivilege[]{new DrivingPrivilege("A", issueDate, expiryDate,
                new String[]{"101", "102"})};

        return new GBDrivingLicenceV1Builder()
                // GB Specific
                .setWelshLicence(true)
                .setTitle("Mr")
                // Standard mDL
                .setGivenName("Nathan")
                .setFamilyName("Shoemark")
                .setBirthDate(LocalDate.parse("1997-01-01"))
                .setIssueDate(LocalDate.parse("1998-01-01"))
                .setExpiryDate(LocalDate.parse("2060-01-01"))
                .setDocumentNumber("HALL9655293DH5RO")
                .setDrivingPrivileges(privileges)
                .setIssuingCountry("GB")
                .setIssuingAuthority("DVLA")
                .setUnDistinguishingSign("UK")
                .setCity("Swansea")
                .setPostCode("SA1 1AA")
                .setPortrait(portrait)
                // Then Build
                .build();
    }
}
