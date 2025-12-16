package uk.gov.dvla.mwc.mso;

import java.time.LocalDateTime;

import uk.gov.dvla.mwc.cbor.DataItem;

/**
 * Represents the validity information for a mobile document.
 * This class encapsulates the time periods during which a document is valid,
 * including when it was signed, when it becomes valid, and when it expires.
 * It extends DataItem to inherit CBOR encoding functionality.
 */
public final class ValidityInfo extends DataItem {

    /**
     * Constructs a new ValidityInfo with the specified time parameters.
     *
     * @param signed     The time when the document was signed
     * @param validFrom  The time from which the document is valid
     * @param validUntil The time until which the document is valid
     */
    public ValidityInfo(final LocalDateTime signed, final LocalDateTime validFrom, final LocalDateTime validUntil) {
        addPair("signed", fromLocalDateTime(signed));
        addPair("validFrom", fromLocalDateTime(validFrom));
        addPair("validUntil", fromLocalDateTime(validUntil));
    }
}
