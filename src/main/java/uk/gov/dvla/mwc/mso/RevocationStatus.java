package uk.gov.dvla.mwc.mso;

import uk.gov.dvla.mwc.cbor.DataItem;

/**
 * Represents the revocation status information for a mobile document.
 * This class encapsulates information about how to check if a document has been revoked.
 * It extends DataItem to inherit CBOR encoding functionality.
 */
public final class RevocationStatus extends DataItem {

    /**
     * Constructs a new RevocationStatus with the specified status index and URI.
     *
     * @param statusIndex The index in the status list
     * @param statusUri   The URI where the status can be checked
     */
    public RevocationStatus(final int statusIndex, final String statusUri) {
        DataItem statusList = new DataItem();
        statusList.addPair("idx", fromUnsignedNumber(statusIndex));
        statusList.addPair("uri", fromString(statusUri));

        addPair("status_list", statusList.encodeAsMap());
    }
}
