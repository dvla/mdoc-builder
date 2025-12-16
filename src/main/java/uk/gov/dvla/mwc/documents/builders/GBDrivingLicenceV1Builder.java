package uk.gov.dvla.mwc.documents.builders;

import uk.gov.dvla.mwc.cbor.objects.DrivingPrivilege;
import uk.gov.dvla.mwc.exceptions.ValidationException;

public final class GBDrivingLicenceV1Builder extends DrivingLicenceV1Builder {
    private static final String GB_NAMESPACE = "org.iso.18013.5.1.GB";

    public GBDrivingLicenceV1Builder setProvisionalDrivingPrivileges(final DrivingPrivilege[] drivingPrivileges) {
        // Allow for easier calling, return early so we don't clear the mandatory check
        if (drivingPrivileges == null || drivingPrivileges.length == 0) {
            return this;
        }
        addIssuerSignedItem(GB_NAMESPACE, "provisional_driving_privileges", drivingPrivileges);
        // driving_privileges or provisional_driving_privileges is required in GBDrivingLicence
        clearMandatoryField("driving_privileges");
        return this;
    }

    public GBDrivingLicenceV1Builder setTitle(String title) {
        // null values are skipped inside the addIssuerSignedItem method
        // This check is to stop .length() on nil
        if (title != null && title.length() > 15) {
            throw new ValidationException("title is too long");
        }
        addIssuerSignedItem(GB_NAMESPACE, "title", title);
        return this;
    }

    public GBDrivingLicenceV1Builder setWelshLicence(final boolean isWelshLicence) {
        addIssuerSignedItem(GB_NAMESPACE, "welsh_licence", isWelshLicence);
        return this;
    }
}
