package uk.gov.dvla.mwc.documents.builders;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uk.gov.dvla.mwc.cbor.Address;
import uk.gov.dvla.mwc.cbor.DQC;
import uk.gov.dvla.mwc.cbor.DrivingPrivilege;
import uk.gov.dvla.mwc.cbor.Entitlement;
import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.mdoc.MDoc;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class CPCV1BuilderTest {

    @Test
    @DisplayName("setIssuerKey sets the key correctly")
    void setIssuerKey_validKey_setsKey() throws IOException {
        // Arrange
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");

        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);

        Entitlement entitlement = new Entitlement(true, LocalDate.now(), LocalDate.now().plusDays(5),
                true, LocalDate.now(), LocalDate.now().plusDays(6)
                );

        Address address = new Address("10 High Street", "Llansamlet", null, null, "Swansea",
                "SA6 7JL","EN", "GB", "123");

        DQC dqc = new DQC(UUID.randomUUID(), UUID.randomUUID(), "DQCNumber1", 10, "CURRENT",
                "NATIONAL", "MP999862267XG9MB", "GB", "JOE", "BLOGGS",
                LocalDate.parse("1990-01-18"), "WALES", "AMENDMENT", LocalDate.now(),
                LocalDate.now().plusDays(30),LocalDateTime.now(), entitlement, UUID.randomUUID(), UUID.randomUUID(),
                address, "999", "DVSA", "ENGLISH", LocalDateTime.now(), LocalDateTime.now());

        DQC[] dqcs = new DQC[]{dqc};

        CPCV1Builder cpcv1Builder = new CPCV1Builder();
        cpcv1Builder.setId(UUID.randomUUID());
        cpcv1Builder.setCpcHolderId(UUID.randomUUID());
        cpcv1Builder.setStatus("CURRENT");
        cpcv1Builder.setType("NATIONAL");
        cpcv1Builder.setEffectiveDate(LocalDate.now().plusDays(1));
        cpcv1Builder.setExpiryDate(LocalDate.now().plusDays(2));
        cpcv1Builder.setSuperseded(LocalDateTime.now().minusDays(1));
        cpcv1Builder.setUpdateReason("INITIAL");
        cpcv1Builder.setCreated(LocalDateTime.now());
        cpcv1Builder.setLastUpdated(LocalDateTime.now());
        cpcv1Builder.setEntitlement(entitlement);
        cpcv1Builder.setDqcs(dqcs);

        Document document = cpcv1Builder.build();

        // Act
        String mDoc = MDoc.builder()
                .setDocument(document)
                .setValidForDays(1)
                .setIssuerKey(keyCert)
                .buildToBase64();

        // Assert
        assertNotNull(mDoc);
    }
}
