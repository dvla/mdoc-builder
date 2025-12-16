package uk.gov.dvla.mwc.mdoc;

import uk.gov.dvla.mwc.cbor.DataArray;
import uk.gov.dvla.mwc.cbor.DataItem;

/**
 * Represents a device response in the mDL (mobile Driving Licence) protocol.
 * This class encapsulates the response data structure that includes document data,
 * version information, and status.
 */
public class DeviceResponse extends DataItem {

    /**
     * Constructs a DeviceResponse with the specified document data.
     * The response includes version 1.0, the document data, and a status of 0 (success).
     *
     * @param doc The document data as a byte array
     */
    public DeviceResponse(byte[] doc) {
        DataArray dataArray = new DataArray();
        dataArray.addMap(doc);

        addPair("version", fromString("1.0"));
        addPair("documents", dataArray.encode());
        addPair("status", fromString("0"));
    }
}
