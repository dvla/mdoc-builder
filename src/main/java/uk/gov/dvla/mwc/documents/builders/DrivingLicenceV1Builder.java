package uk.gov.dvla.mwc.documents.builders;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import uk.gov.dvla.mwc.cbor.objects.DrivingPrivilege;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.exceptions.ValidationException;

public class DrivingLicenceV1Builder extends AbstractDocumentBuilder {
    private static final String NAMESPACE = "org.iso.18013.5.1";

    private static final String FAMILY_NAME = "family_name";
    private static final String GIVEN_NAME = "given_name";
    private static final String BIRTH_DATE = "birth_date";
    private static final String ISSUE_DATE = "issue_date";
    private static final String EXPIRY_DATE = "expiry_date";
    private static final String ISSUING_COUNTRY = "issuing_country";
    private static final String ISSUING_AUTHORITY = "issuing_authority";
    private static final String DOCUMENT_NUMBER = "document_number";
    private static final String PORTRAIT = "portrait";
    private static final String DRIVING_PRIVILEGES = "driving_privileges";
    private static final String UN_DISTINGUISHING_SIGN = "un_distinguishing_sign";

    private static final List<String> MANDATORY_FIELD_NAMES = List.of(
            FAMILY_NAME,
            GIVEN_NAME,
            BIRTH_DATE,
            ISSUE_DATE,
            EXPIRY_DATE,
            ISSUING_COUNTRY,
            ISSUING_AUTHORITY,
            DOCUMENT_NUMBER,
            PORTRAIT,
            DRIVING_PRIVILEGES,
            UN_DISTINGUISHING_SIGN
    );

    private final List<String> mandatoryFields = new ArrayList<>(MANDATORY_FIELD_NAMES);

    public DrivingLicenceV1Builder setFamilyName(final String familyName) {
        nullCheck(familyName, FAMILY_NAME);
        if (familyName.length() > 150) {
            throw new ValidationException("familyName is too long");
        }
        mandatoryFields.remove(FAMILY_NAME);
        addIssuerSignedItem(NAMESPACE, FAMILY_NAME, familyName);
        return this;
    }

    public DrivingLicenceV1Builder setGivenName(final String givenName) {
        nullCheck(givenName, GIVEN_NAME);
        if (givenName.length() > 150) {
            throw new ValidationException("givenName is too long");
        }
        mandatoryFields.remove(GIVEN_NAME);
        addIssuerSignedItem(NAMESPACE, GIVEN_NAME, givenName);
        return this;
    }

    public DrivingLicenceV1Builder setBirthDate(LocalDate birthDate) {
        nullCheck(birthDate, BIRTH_DATE);
        addIssuerSignedItem(NAMESPACE, BIRTH_DATE, birthDate);
        // Leave as current timezone as if 00:00:00 BST on 18th birthday, would still be 18
        // Instead thinking it's 23:00:00 UTC the day before thinking they are still 17
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        mandatoryFields.remove(BIRTH_DATE);

        addIssuerSignedItem(NAMESPACE, "age_over_18", age >= 18);
        addIssuerSignedItem(NAMESPACE, "age_over_21", age >= 21);
        addIssuerSignedItem(NAMESPACE, "age_over_25", age >= 25);

        return this;
    }

    public DrivingLicenceV1Builder setIssueDate(LocalDate issueDate) {
        nullCheck(issueDate, ISSUE_DATE);
        mandatoryFields.remove(ISSUE_DATE);
        addIssuerSignedItem(NAMESPACE, ISSUE_DATE, issueDate);
        return this;
    }

    public DrivingLicenceV1Builder setExpiryDate(LocalDate expiryDate) {
        nullCheck(expiryDate, EXPIRY_DATE);
        mandatoryFields.remove(EXPIRY_DATE);
        addIssuerSignedItem(NAMESPACE, EXPIRY_DATE, expiryDate);
        return this;
    }

    public DrivingLicenceV1Builder setIssuingCountry(final String issuingCountry) {
        nullCheck(issuingCountry, ISSUING_COUNTRY);
        if (issuingCountry.length() > 2) {
            throw new ValidationException("issuingCountry is too long");
        }
        mandatoryFields.remove(ISSUING_COUNTRY);
        addIssuerSignedItem(NAMESPACE, ISSUING_COUNTRY, issuingCountry);
        return this;
    }

    public DrivingLicenceV1Builder setIssuingAuthority(String issuingAuthority) {
        nullCheck(issuingAuthority, ISSUING_AUTHORITY);
        mandatoryFields.remove(ISSUING_AUTHORITY);
        addIssuerSignedItem(NAMESPACE, ISSUING_AUTHORITY, issuingAuthority);
        return this;
    }

    public DrivingLicenceV1Builder setDocumentNumber(String documentNumber) {
        nullCheck(documentNumber, DOCUMENT_NUMBER);
        mandatoryFields.remove(DOCUMENT_NUMBER);
        addIssuerSignedItem(NAMESPACE, DOCUMENT_NUMBER, documentNumber);
        return this;
    }

    public DrivingLicenceV1Builder setPortrait(final byte[] portrait) {
        nullCheck(portrait, PORTRAIT);
        if (portrait.length > 1_000_000) {
            throw new ValidationException(
                    "portrait is too large, max 1MB allowed. Actual length: "
                            + portrait.length
                            + " bytes."
            );
        } else if (portrait.length == 0) {
            throw new ValidationException(
                    "portrait is empty"
            );
        }
        byte[] firstTwoBytes = Arrays.copyOfRange(portrait, 0, 2);
        byte[] jfifBytes = new byte[]{(byte) 0xFF, (byte) 0xD8};
        byte[] jp2Bytes = new byte[]{(byte) 0xFF, (byte) 0x00, (byte) 0x00};

        if (!Arrays.equals(firstTwoBytes, jfifBytes) && !Arrays.equals(firstTwoBytes, jp2Bytes)) {
            throw new ValidationException("portrait is not a valid JPEG or JPEG2000 image. Requires to be in JFIF or " +
                    "JP2 format.");
        }
        mandatoryFields.remove(PORTRAIT);
        addIssuerSignedItem(NAMESPACE, PORTRAIT, portrait);
        return this;
    }

    public DrivingLicenceV1Builder setDrivingPrivileges(DrivingPrivilege[] drivingPrivileges) {
        // Allow for easier calling, return early so we don't clear the mandatory check
        if (drivingPrivileges == null || drivingPrivileges.length == 0) {
            return this;
        }
        mandatoryFields.remove(DRIVING_PRIVILEGES);
        addIssuerSignedItem(NAMESPACE, DRIVING_PRIVILEGES, drivingPrivileges);
        return this;
    }

    public DrivingLicenceV1Builder setBirthPlace(String birthPlace) {
        addIssuerSignedItem(NAMESPACE, "birth_place", birthPlace);
        return this;
    }

    public DrivingLicenceV1Builder setUnDistinguishingSign(String unDistinguishingSign) {
        nullCheck(unDistinguishingSign, UN_DISTINGUISHING_SIGN);
        mandatoryFields.remove(UN_DISTINGUISHING_SIGN);
        addIssuerSignedItem(NAMESPACE, UN_DISTINGUISHING_SIGN, unDistinguishingSign);
        return this;
    }

    public DrivingLicenceV1Builder setAddress(String residentAddress) {
        addIssuerSignedItem(NAMESPACE, "resident_address", residentAddress);
        return this;
    }

    public DrivingLicenceV1Builder setPostCode(String postCode) {
        addIssuerSignedItem(NAMESPACE, "resident_postal_code", postCode);
        return this;
    }

    public DrivingLicenceV1Builder setCity(String city) {
        addIssuerSignedItem(NAMESPACE, "resident_city", city);
        return this;
    }

    void validateMandatoryFields() throws ValidationException {
        if (!mandatoryFields.isEmpty()) {
            throw new ValidationException("Missing mandatory fields: " + String.join(", ", mandatoryFields));
        }
    }

    public Document build() throws ValidationException {
        return super.build("org.iso.18013.5.1.mDL");
    }

    /*
        Only purpose is to allow clearing mandatory field flag from extended class
        Without needing to override every method
        Is not needed when implementing a new document
     */
    protected void clearMandatoryField(String field) {
        mandatoryFields.remove(field);
    }
}
