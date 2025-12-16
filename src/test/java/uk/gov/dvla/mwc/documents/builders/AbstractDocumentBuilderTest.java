package uk.gov.dvla.mwc.documents.builders;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.dvla.mwc.issuersigned.IssuerSignedItem;
import uk.gov.dvla.mwc.parser.MdocParser;

class AbstractDocumentBuilderTest {

    @Test
    @DisplayName("addIssuerSignedItem does not add null values")
    void addIssuerSignedItem_nullValue_doesNotAddItem() {
        // Arrange
        TestDocumentBuilder builder = new TestDocumentBuilder();
        String namespace = "test.namespace";
        String claim = "test.claim";

        // Act
        builder.testAddIssuerSignedItem(namespace, claim, null);

        // Assert
        Map<String, List<IssuerSignedItem>> namespaceItems = builder.getNamespaceItems();
        assertTrue(namespaceItems.isEmpty() || !namespaceItems.containsKey(namespace));
    }

    @Test
    @DisplayName("addIssuerSignedItem does add empty string values")
    void addIssuerSignedItem_emptyStringValue_doesAddItem() {
        // Arrange
        TestDocumentBuilder builder = new TestDocumentBuilder();
        String namespace = "test.namespace";
        String claim = "test.claim";
        String value = "";

        // Act
        builder.testAddIssuerSignedItem(namespace, claim, value);

        // Assert
        IssuerSignedItem namespaceItem = builder.getNamespaceItems().get(namespace).getFirst();
        // Required before encoding
        namespaceItem.setDigestId(1);
        MdocParser parser = MdocParser.parse(namespaceItem.encode());
        assertEquals("", parser.findValueByKey(claim));
    }

    @Test
    @DisplayName("addIssuerSignedItem adds valid values")
    void addIssuerSignedItem_validValue_addsItem() {
        // Arrange
        TestDocumentBuilder builder = new TestDocumentBuilder();
        String namespace = "test.namespace";
        String claim = "test.claim";
        String value = "test.value";

        // Act
        builder.testAddIssuerSignedItem(namespace, claim, value);

        // Assert
        Map<String, List<IssuerSignedItem>> namespaceItems = builder.getNamespaceItems();
        assertFalse(namespaceItems.isEmpty());
        assertTrue(namespaceItems.containsKey(namespace));
        assertFalse(namespaceItems.get(namespace).isEmpty());
    }

    @Test
    @DisplayName("populateDigests assigns digest IDs to all IssuerSignedItems")
    void populateDigests_assignsDigestIdsToAllItems() {
        // Arrange
        TestDocumentBuilder builder = new TestDocumentBuilder();
        String namespace1 = "test.namespace1";
        String namespace2 = "test.namespace2";

        // Add multiple items to multiple namespaces
        builder.testAddIssuerSignedItem(namespace1, "claim1", "value1");
        builder.testAddIssuerSignedItem(namespace1, "claim2", "value2");
        builder.testAddIssuerSignedItem(namespace2, "claim3", "value3");

        builder.testPopulateDigests();

        Map<String, List<IssuerSignedItem>> namespaceItems = builder.getNamespaceItems();

        // Check that all items have a digest ID assigned
        for (List<IssuerSignedItem> items : namespaceItems.values()) {
            for (IssuerSignedItem item : items) {
                assertNotEquals(-1, item.getDigestId(), "Digest ID should be assigned");
            }
        }

        // Check that all digest IDs are unique
        List<Integer> digestIDs = namespaceItems.values().stream()
                .flatMap(List::stream)
                .map(IssuerSignedItem::getDigestId)
                .toList();

        assertEquals(digestIDs.size(), digestIDs.stream().distinct().count(), "All digest IDs should be unique");
    }
}
