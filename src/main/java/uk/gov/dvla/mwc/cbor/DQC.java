package uk.gov.dvla.mwc.cbor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class DQC extends DataItem {
    private final byte[] id;
    private final byte[] cpcId;
    private final byte[] dqcNumber;
    private final byte[] issueNumber;
    private final byte[] cardStatus;
    private final byte[] type;
    private final byte[] drivingLicenceNumber;
    private final byte[] countryOfIssue;
    private final byte[] firstNames;
    private final byte[] lastName;
    private final byte[] dateOfBirth;
    private final byte[] countryOfBirth;
    private final byte[] issueReason;
    private final byte[] cardIssueDate;
    private final byte[] cardExpiryDate;
    private final byte[] entitlement;
    private final byte[] cardSuperseded;
    private final byte[] photographId;
    private final byte[] signatureId;
    private final byte[] address;
    private final byte[] administrativeId;
    private final byte[] competentAuthority;
    private final byte[] licenceLanguage;
    private final byte[] created;
    private final byte[] lastUpdated;


    public DQC(UUID id, UUID cpcId, String dqcNumber, Integer issueNumber, String cardStatus, String type, String drivingLicenceNumber,
               String countryOfIssue, String firstNames, String lastName, LocalDate dateOfBirth, String countryOfBirth,
               String issueReason, LocalDate cardIssueDate, LocalDate cardExpiryDate, LocalDateTime cardSuperseded,
               Entitlement entitlement, UUID photographId, UUID signatureId, Address address, String administrativeId,
               String competentAuthority, String licenceLanguage, LocalDateTime created, LocalDateTime lastUpdated) {

        this.id = fromString(id.toString());
        this.cpcId = fromString(cpcId.toString());
        this.dqcNumber = fromString(dqcNumber);
        this.issueNumber = fromInteger(issueNumber);
        this.cardStatus = fromString(cardStatus);
        this.type = fromString(type);
        this.drivingLicenceNumber = fromString(drivingLicenceNumber);
        this.countryOfIssue = fromString(countryOfIssue);
        this.firstNames = fromString(firstNames);
        this.lastName = fromString(lastName);
        this.dateOfBirth = fromDate(dateOfBirth);
        this.countryOfBirth = fromString(countryOfBirth);
        this.issueReason = fromString(issueReason);
        this.cardIssueDate = fromDate(cardIssueDate);
        this.cardExpiryDate = fromDate(cardExpiryDate);
        this.cardSuperseded = fromLocalDateTime(cardSuperseded);
        this.entitlement = entitlement.encode();
        this.photographId = fromString(photographId.toString());
        this.signatureId = fromString(signatureId.toString());
        this.address = address.encode();
        this.administrativeId = fromString(administrativeId);
        this.competentAuthority = fromString(competentAuthority);
        this.licenceLanguage = fromString(licenceLanguage);
        this.created = fromLocalDateTime(created);
        this.lastUpdated = fromLocalDateTime(lastUpdated);
    }

    public byte[] encode() {
        addPair("id", id);
        addPair("cpc_id", cpcId);
        addPair("dqc_number", dqcNumber);
        addPair("issue_number", issueNumber);
        addPair("card_status", cardStatus);
        addPair("type", type);
        addPair("driving_licence_number", drivingLicenceNumber);
        addPair("country_of_issue", countryOfIssue);
        addPair("first_names", firstNames);
        addPair("last_name", lastName);
        addPair("date_of_birth", dateOfBirth);
        addPair("country_of_birth", countryOfBirth);
        addPair("issue_reason", issueReason);
        addPair("card_issue_date", cardIssueDate);
        addPair("card_expiry_date", cardExpiryDate);
        addPair("card_superseded", cardSuperseded);
        addPair("entitlement", entitlement);
        addPair("photograph_id", photographId);
        addPair("signature_id", signatureId);
        addPair("address", address);
        addPair("administrative_id", administrativeId);
        addPair("competent_authority", competentAuthority);
        addPair("licence_language", licenceLanguage);
        addPair("created", created);
        addPair("last_updated", lastUpdated);

        return encodeAsMap();
    }
}