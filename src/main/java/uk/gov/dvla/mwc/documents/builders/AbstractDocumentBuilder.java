package uk.gov.dvla.mwc.documents.builders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import uk.gov.dvla.mwc.cbor.DataValue;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.exceptions.ValidationException;
import uk.gov.dvla.mwc.issuersigned.IssuerSignedItem;

public abstract class AbstractDocumentBuilder {

    protected final Map<String, List<IssuerSignedItem>> namespaceItems = new HashMap<>();

    private List<Integer> digestArray;
    private int itemCount = 0;

    private void generateDigests(int size) {
        digestArray = IntStream.range(0, size).boxed().collect(Collectors.toList());
        Collections.shuffle(digestArray);
    }

    private int getNextDigest() {
        return digestArray.removeFirst();
    }

    protected void addIssuerSignedItem(String namespace, String claim, Object value) {
        if (value == null) {
            // Don't add null claims
            return;
        }
        namespaceItems.computeIfAbsent(namespace, k -> new ArrayList<>())
                .add(new IssuerSignedItem(claim, new DataValue(value)));

        itemCount++;
    }

    protected void populateDigests() {
        generateDigests(itemCount);
        for (var entry : namespaceItems.entrySet()) {
            for (IssuerSignedItem i : entry.getValue()) {
                i.setDigestId(getNextDigest());
            }
        }
    }

    public Document build(String docType) throws ValidationException {
        validateMandatoryFields();
        populateDigests();
        return new Document(this.namespaceItems, docType);
    }

    protected void nullCheck(Object value, String parameter) throws ValidationException {
        if (value == null) {
            throw new ValidationException(parameter + " must contain a value and cannot be null");
        }
    }

    abstract void validateMandatoryFields();

    public abstract Document build();
}
