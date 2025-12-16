package uk.gov.dvla.mwc.documents.builders;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import uk.gov.dvla.mwc.cbor.PassportMatches;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.exceptions.ValidationException;

public class PassportV1Builder extends AbstractDocumentBuilder {
    private static final String NAMESPACE = "org.iso.18013.5.1";

    private static final String PASSPORT_NUMBER = "passport_number";
    private static final String DATE_OF_ISSUE = "date_of_issue";
    private static final String DATE_OF_EXPIRY = "date_of_expiry";
    private static final String TITLE = "title";
    private static final String GIVEN_NAME = "given_name";
    private static final String FAMILY_NAME = "family_name";
    private static final String DATE_OF_BIRTH = "date_of_birth";
    private static final String GENDER = "gender";
    private static final String COUNTRY_OF_BIRTH = "country_of_birth";
    private static final String PORTRAIT = "portrait";
    private static final String SIGNATURE = "signature";
    private static final String OBSERVATIONS = "observations";
    private static final String PASSPORT_MATCHES = "passport_matches";
    private static final String CANCELLATION_REASON = "cancellation_reason";

    private static final List<String> MANDATORY_FIELD_NAMES = List.of(
            PASSPORT_NUMBER,
            DATE_OF_ISSUE,
            DATE_OF_EXPIRY,
            TITLE,
            GIVEN_NAME,
            FAMILY_NAME,
            DATE_OF_BIRTH,
            GENDER,
            COUNTRY_OF_BIRTH,
            PORTRAIT,
            SIGNATURE,
            OBSERVATIONS,
            PASSPORT_MATCHES
    );

    private final List<String> mandatoryFields = new ArrayList<>(MANDATORY_FIELD_NAMES);

    public PassportV1Builder setFamilyName(final String familyName) {
        nullCheck(familyName, FAMILY_NAME);
        if (familyName.length() > 150) {
            throw new ValidationException("familyName is too long");
        }
        mandatoryFields.remove(FAMILY_NAME);
        addIssuerSignedItem(NAMESPACE, FAMILY_NAME, familyName);
        return this;
    }

    public PassportV1Builder setGivenName(final String givenName) {
        nullCheck(givenName, GIVEN_NAME);
        if (givenName.length() > 150) {
            throw new ValidationException("givenName is too long");
        }
        mandatoryFields.remove(GIVEN_NAME);
        addIssuerSignedItem(NAMESPACE, GIVEN_NAME, givenName);
        return this;
    }

    public PassportV1Builder setPassportNumber(final String familyName) {
        nullCheck(familyName, PASSPORT_NUMBER);
        if (familyName.length() > 10) {
            throw new ValidationException("passportNumber is too long");
        }
        mandatoryFields.remove(PASSPORT_NUMBER);
        addIssuerSignedItem(NAMESPACE, PASSPORT_NUMBER, familyName);
        return this;
    }

    public PassportV1Builder setDateOfBirth(LocalDate dateOfBirth) {
        nullCheck(dateOfBirth, DATE_OF_BIRTH);
        addIssuerSignedItem(NAMESPACE, DATE_OF_BIRTH, dateOfBirth);
        // Leave as current timezone as if 00:00:00 BST on 18th birthday, would still be 18
        // Instead thinking it's 23:00:00 UTC the day before thinking they are still 17
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        mandatoryFields.remove(DATE_OF_BIRTH);

        addIssuerSignedItem(NAMESPACE, "age_over_18", age >= 18);
        addIssuerSignedItem(NAMESPACE, "age_over_21", age >= 21);
        addIssuerSignedItem(NAMESPACE, "age_over_25", age >= 25);

        return this;
    }

    public PassportV1Builder setDateOfIssue(LocalDate dateOfIssue) {
        nullCheck(dateOfIssue, DATE_OF_ISSUE);
        mandatoryFields.remove(DATE_OF_ISSUE);
        addIssuerSignedItem(NAMESPACE, DATE_OF_ISSUE, dateOfIssue);
        return this;
    }

    public PassportV1Builder setDateOfExpiry(LocalDate dateOfExpiry) {
        nullCheck(dateOfExpiry, DATE_OF_EXPIRY);
        mandatoryFields.remove(DATE_OF_EXPIRY);
        addIssuerSignedItem(NAMESPACE, DATE_OF_EXPIRY, dateOfExpiry);
        return this;
    }

    public PassportV1Builder setTitle(String title) {
        nullCheck(title, TITLE);
        // null values are skipped inside the addIssuerSignedItem method
        // This check is to stop .length() on nil
        if (title != null && title.length() > 15) {
            throw new ValidationException("title is too long");
        }
        mandatoryFields.remove(TITLE);
        addIssuerSignedItem(NAMESPACE, "title", title);
        return this;
    }

    public PassportV1Builder setGender(String gender) {
        nullCheck(gender, GENDER);
        if (gender != null && gender.length() > 15) {
            throw new ValidationException("gender is too long");
        }
        mandatoryFields.remove(GENDER);
        addIssuerSignedItem(NAMESPACE, "gender", gender);
        return this;
    }

    public PassportV1Builder setCountryOfBirth(final String countryOfBirth) {
        nullCheck(countryOfBirth, COUNTRY_OF_BIRTH);
        if (countryOfBirth.length() > 20) {
            throw new ValidationException("countryOfBirth is too long");
        }
        mandatoryFields.remove(COUNTRY_OF_BIRTH);
        addIssuerSignedItem(NAMESPACE, COUNTRY_OF_BIRTH, countryOfBirth);
        return this;
    }

    public PassportV1Builder setCancellationReason(String cancellationReason) {
        addIssuerSignedItem(NAMESPACE, CANCELLATION_REASON, cancellationReason);
        return this;
    }

    public PassportV1Builder setPortrait(final byte[] portrait) {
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

    public PassportV1Builder setSignature(final byte[] signature) {
        nullCheck(signature, SIGNATURE);
        if (signature.length > 1_000_000) {
            throw new ValidationException(
                    "signature is too large, max 1MB allowed. Actual length: "
                            + signature.length
                            + " bytes."
            );
        } else if (signature.length == 0) {
            throw new ValidationException(
                    "signature is empty"
            );
        }

        mandatoryFields.remove(SIGNATURE);
        addIssuerSignedItem(NAMESPACE, SIGNATURE, signature);
        return this;
    }

    public PassportV1Builder setObservations(String[] observations) {
        nullCheck(observations, OBSERVATIONS);
        mandatoryFields.remove(OBSERVATIONS);
        addIssuerSignedItem(NAMESPACE, OBSERVATIONS, observations);
        return this;
    }

    public PassportV1Builder setMatches(PassportMatches matches) {
        nullCheck(matches, PASSPORT_MATCHES);
        mandatoryFields.remove(PASSPORT_MATCHES);
        addIssuerSignedItem(NAMESPACE, PASSPORT_MATCHES, matches);
        return this;
    }

    void validateMandatoryFields() throws ValidationException {
        if (!mandatoryFields.isEmpty()) {
            throw new ValidationException("Missing mandatory fields: " + String.join(", ", mandatoryFields));
        }
    }

    public Document build() throws ValidationException {
        return super.build("org.iso.18013.5.1.passport");
    }
}
