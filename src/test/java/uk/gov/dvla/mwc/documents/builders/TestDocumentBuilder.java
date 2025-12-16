package uk.gov.dvla.mwc.documents.builders;

import java.util.List;
import java.util.Map;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.issuersigned.IssuerSignedItem;

public class TestDocumentBuilder extends AbstractDocumentBuilder {
    public void testAddIssuerSignedItem(String namespace, String claim, Object value) {
        addIssuerSignedItem(namespace, claim, value);
    }

    @SuppressFBWarnings("EI_EXPOSE_REP")
    public Map<String, List<IssuerSignedItem>> getNamespaceItems() {
        return namespaceItems;
    }

    public void testPopulateDigests() {
        populateDigests();
    }

    public void validateMandatoryFields() {
        // Do nothing
    }

    @Override
    public Document build() {
        return super.build("org.iso.18013.5.1.mDL");
    }
}
