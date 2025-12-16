package uk.gov.dvla.mwc.documents.builders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import uk.gov.dvla.mwc.cbor.DQC;
import uk.gov.dvla.mwc.cbor.DrivingPrivilege;
import uk.gov.dvla.mwc.cbor.Entitlement;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.exceptions.ValidationException;

public class CPCV1Builder extends AbstractDocumentBuilder {
    private static final String NAMESPACE = "uk.gov.dvla.99999.9.9";

    private static final String ID = "id";
    private static final String CPC_HOLDER_ID = "cpc_holder_id";
    private static final String STATUS = "status";
    private static final String TYPE = "type";
    private static final String EFFECTIVE_DATE = "effective_date";
    private static final String EXPIRY_DATE = "expiry_date";
    private static final String SUPERSEDED = "superseded";
    private static final String UPDATE_REASON = "update_reason";
    private static final String CREATED = "created";
    private static final String LAST_UPDATED = "last_updated";
    private static final String ENTITLEMENT = "entitlement";
    private static final String DQCS = "dqcs";

    private static final List<String> MANDATORY_FIELD_NAMES = List.of(
            ID,
            CPC_HOLDER_ID,
            STATUS,
            EFFECTIVE_DATE,
            EXPIRY_DATE,
            UPDATE_REASON,
            CREATED,
            ENTITLEMENT
    );

    private final List<String> mandatoryFields = new ArrayList<>(MANDATORY_FIELD_NAMES);

    public CPCV1Builder setId(final UUID id) {
        nullCheck(id, ID);
        mandatoryFields.remove(ID);
        addIssuerSignedItem(NAMESPACE, ID, id.toString());
        return this;
    }

    public CPCV1Builder setCpcHolderId(final UUID cpcHolderId) {
        nullCheck(cpcHolderId, CPC_HOLDER_ID);
        mandatoryFields.remove(CPC_HOLDER_ID);
        addIssuerSignedItem(NAMESPACE, CPC_HOLDER_ID, cpcHolderId.toString());
        return this;
    }

    public CPCV1Builder setStatus(String status) {
        nullCheck(status, STATUS);
        if (!List.of("CURRENT", "REVOKED", "SUPERSEDED").contains(status.toUpperCase())) {
            throw new ValidationException(String.format("Status: %s does not match one of CURRENT, REVOKED, SUPERSEDED", status));
        }
        mandatoryFields.remove(STATUS);
        addIssuerSignedItem(NAMESPACE, STATUS, status.toUpperCase());
        return this;
    }

    public CPCV1Builder setType(String type) {
        nullCheck(type, TYPE);
        if (!List.of("NATIONAL", "INTERNATIONAL").contains(type.toUpperCase())) {
            throw new ValidationException(String.format("Type: %s does not match one of NATIONAL, INTERNATIONAL", type));
        }
        addIssuerSignedItem(NAMESPACE, TYPE, type.toUpperCase());
        return this;
    }

    public CPCV1Builder setEffectiveDate(LocalDate effectiveDate) {
        nullCheck(effectiveDate, EFFECTIVE_DATE);
        mandatoryFields.remove(EFFECTIVE_DATE);
        addIssuerSignedItem(NAMESPACE, EFFECTIVE_DATE, effectiveDate);
        return this;
    }

    public CPCV1Builder setExpiryDate(LocalDate expiryDate) {
        nullCheck(expiryDate, EXPIRY_DATE);
        mandatoryFields.remove(EXPIRY_DATE);
        addIssuerSignedItem(NAMESPACE, EXPIRY_DATE, expiryDate);
        return this;
    }

    public CPCV1Builder setSuperseded(LocalDateTime superseded) {
        nullCheck(superseded, SUPERSEDED);
        addIssuerSignedItem(NAMESPACE, SUPERSEDED, superseded);
        return this;
    }

    public CPCV1Builder setUpdateReason(String updateReason) {
        nullCheck(updateReason, UPDATE_REASON);
        if (!List.of("INITIAL", "PERIODIC", "EXTENSION", "AMENDMENT", "REVOCATION", "CHANGE_OF_PERSONAL_DETAILS", "REPLACEMENT").contains(updateReason.toUpperCase())) {
            throw new ValidationException(String.format("Update Reason: %s does not match one of INITIAL, PERIODIC, EXTENSION, AMENDMENT, REVOCATION, CHANGE_OF_PERSONAL_DETAILS, REPLACEMENT", updateReason));
        }
        mandatoryFields.remove(UPDATE_REASON);
        addIssuerSignedItem(NAMESPACE, UPDATE_REASON, updateReason.toUpperCase());
        return this;
    }

    public CPCV1Builder setCreated(LocalDateTime created) {
        nullCheck(created, CREATED);
        mandatoryFields.remove(CREATED);
        addIssuerSignedItem(NAMESPACE, CREATED, created);
        return this;
    }

    public CPCV1Builder setLastUpdated(LocalDateTime lastUpdated) {
        nullCheck(lastUpdated, LAST_UPDATED);
        addIssuerSignedItem(NAMESPACE, LAST_UPDATED, lastUpdated);
        return this;
    }

        public CPCV1Builder setEntitlement(Entitlement entitlement) {
        // Allow for easier calling, return early so we don't clear the mandatory check
        nullCheck(entitlement, ENTITLEMENT);
        addIssuerSignedItem(NAMESPACE, ENTITLEMENT, entitlement);
        mandatoryFields.remove(ENTITLEMENT);
        return this;
    }

    public CPCV1Builder setDqcs(DQC[] dqcs) {
        // Allow for easier calling, return early so we don't clear the mandatory check
        mandatoryFields.remove(DQCS);
        addIssuerSignedItem(NAMESPACE, DQCS, dqcs);
        return this;
    }

    void validateMandatoryFields() throws ValidationException {
        if (!mandatoryFields.isEmpty()) {
            throw new ValidationException("Missing mandatory fields: " + String.join(", ", mandatoryFields));
        }
    }

    public Document build() throws ValidationException {
        return super.build("uk.gov.dvla.99999.9.9.CPC");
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
