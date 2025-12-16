package uk.gov.dvla.mwc.documents;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import uk.gov.dvla.mwc.cbor.DataArray;
import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.issuersigned.IssuerSignedItem;

public class Document {
    private final Map<String, List<IssuerSignedItem>> namespaceItems;
    private final String docType;

    public Document(Map<String, List<IssuerSignedItem>> namespaceItems, String docType) {
        this.namespaceItems = Collections.unmodifiableMap(namespaceItems);
        this.docType = docType;
    }

    public byte[] encodeNamespaces() {
        DataItem item = new DataItem();
        for (Map.Entry<String, List<IssuerSignedItem>> entry : namespaceItems.entrySet()) {
            item.addPair(entry.getKey(), encodeNamespace(entry.getValue()));
        }
        return item.encodeAsMap();
    }

    public String getDocType() {
        return docType;
    }

    private byte[] encodeNamespace(List<IssuerSignedItem> items) {
        DataArray array = new DataArray();
        for (IssuerSignedItem issuerSignedItem : items) {
            array.addMap(issuerSignedItem.encode());
        }
        return array.encode();
    }

    public byte[] generateDigests(DigestAlgorithm digestAlgorithm) throws NoSuchAlgorithmException {
        DataItem digests = new DataItem();
        for (Map.Entry<String, List<IssuerSignedItem>> entry : namespaceItems.entrySet()) {
            digests.addPair(entry.getKey(), generateNamespaceDigests(entry.getValue(), digestAlgorithm));
        }
        return digests.encodeAsMap();
    }

    public List<String> getNamespaceKeys() {
        return List.copyOf(namespaceItems.keySet());
    }

    private byte[] generateNamespaceDigests(
            List<IssuerSignedItem> items,
            DigestAlgorithm digestAlgorithm
    ) throws NoSuchAlgorithmException {
        DataItem namespaceItem = new DataItem();
        for (IssuerSignedItem issuerSignedItem : items) {
            byte[] encoded = MessageDigest.getInstance(digestAlgorithm.toString()).digest(issuerSignedItem.encode());
            namespaceItem.addIdPair(issuerSignedItem.getDigestId(), issuerSignedItem.fromByteString(encoded));
        }
        return namespaceItem.encodeAsMap();
    }
}
