package uk.gov.dvla.mwc.documents;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.issuersigned.IssuerSignedItem;

class DocumentTest {

    @Test
    @DisplayName("getDocType returns the default document type")
    void getDocType_returnsDefaultDocumentType() {
        // Arrange
        Map<String, List<IssuerSignedItem>> namespaceItems = new HashMap<>();
        Document document = new TestDocument(namespaceItems);

        // Act
        String result = document.getDocType();

        // Assert
        assertEquals("DOCTYPE", result);
    }

    @Test
    @DisplayName("encodeNamespaces encodes namespaces correctly")
    void encodeNamespaces_validNamespaces_encodesCorrectly() {
        // Arrange
        Map<String, List<IssuerSignedItem>> namespaceItems = new HashMap<>();

        // Create a mock IssuerSignedItem
        IssuerSignedItem mockItem = Mockito.mock(IssuerSignedItem.class);
        byte[] mockEncodedItem = {0x01, 0x02, 0x03};
        when(mockItem.encode()).thenReturn(mockEncodedItem);

        // Add the mock item to a namespace
        List<IssuerSignedItem> items = new ArrayList<>();
        items.add(mockItem);
        namespaceItems.put("test.namespace", items);

        Document document = new TestDocument(namespaceItems);

        // Act
        byte[] result = document.encodeNamespaces();
        byte[] emptyResult = new TestDocument(new HashMap<>()).encodeNamespaces();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        // Verify that adding items actually changes the result
        assertTrue(result.length > emptyResult.length, "Result with items should be larger than empty result");
    }

    @Test
    @DisplayName("encodeNamespaces handles empty namespaces")
    void encodeNamespaces_emptyNamespaces_encodesCorrectly() {
        // Arrange
        Map<String, List<IssuerSignedItem>> namespaceItems = new HashMap<>();
        Document document = new TestDocument(namespaceItems);

        // Act
        byte[] result = document.encodeNamespaces();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0); // Even empty maps have some bytes
    }

    @Test
    @DisplayName("generateDigests generates digests correctly")
    void generateDigests_validNamespaces_generatesDigestsCorrectly() throws NoSuchAlgorithmException {
        // Arrange
        Map<String, List<IssuerSignedItem>> namespaceItems = new HashMap<>();

        // Create a mock IssuerSignedItem
        IssuerSignedItem mockItem = Mockito.mock(IssuerSignedItem.class);
        byte[] mockEncodedItem = {0x01, 0x02, 0x03};
        when(mockItem.encode()).thenReturn(mockEncodedItem);
        when(mockItem.getDigestId()).thenReturn(1);
        when(mockItem.fromByteString(Mockito.any())).thenReturn(new byte[]{0x04, 0x05, 0x06});

        // Add the mock item to a namespace
        List<IssuerSignedItem> items = new ArrayList<>();
        items.add(mockItem);
        namespaceItems.put("test.namespace", items);

        Document document = new TestDocument(namespaceItems);

        // Act
        byte[] result = document.generateDigests(DigestAlgorithm.SHA256);
        byte[] emptyResult = new TestDocument(new HashMap<>()).generateDigests(DigestAlgorithm.SHA256);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        // Verify that adding items actually changes the result
        assertTrue(result.length > emptyResult.length, "Result with items should be larger than empty result");
    }

    @Test
    @DisplayName("generateDigests handles empty namespaces")
    void generateDigests_emptyNamespaces_generatesDigestsCorrectly() throws NoSuchAlgorithmException {
        // Arrange
        Map<String, List<IssuerSignedItem>> namespaceItems = new HashMap<>();
        Document document = new TestDocument(namespaceItems);

        // Act
        byte[] result = document.generateDigests(DigestAlgorithm.SHA256);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0); // Even empty maps have some bytes
    }

    @Test
    @DisplayName("generateDigests handles NoSuchAlgorithmException")
    void generateDigests_invalidAlgorithm_throwsNoSuchAlgorithmException() {
        // Arrange
        Map<String, List<IssuerSignedItem>> namespaceItems = new HashMap<>();

        // Create a mock IssuerSignedItem that will cause NoSuchAlgorithmException
        IssuerSignedItem mockItem = Mockito.mock(IssuerSignedItem.class);

        // Add the mock item to a namespace
        List<IssuerSignedItem> items = new ArrayList<>();
        items.add(mockItem);
        namespaceItems.put("test.namespace", items);

        Document document = new TestDocument(namespaceItems);

        // Create a mock DigestAlgorithm that will return an invalid algorithm name
        DigestAlgorithm mockAlgorithm = Mockito.mock(DigestAlgorithm.class);
        when(mockAlgorithm.toString()).thenReturn("INVALID_ALGORITHM");

        // Act & Assert
        assertThrows(NoSuchAlgorithmException.class, () -> document.generateDigests(mockAlgorithm));
    }

    @Test
    @DisplayName("encodeNamespaces with multiple namespaces produces different result than single namespace")
    void encodeNamespaces_multipleNamespaces_producesDifferentResult() {
        // Arrange
        Map<String, List<IssuerSignedItem>> singleNamespace = new HashMap<>();
        Map<String, List<IssuerSignedItem>> multipleNamespaces = new HashMap<>();

        IssuerSignedItem mockItem1 = Mockito.mock(IssuerSignedItem.class);
        when(mockItem1.encode()).thenReturn(new byte[]{0x01, 0x02});

        IssuerSignedItem mockItem2 = Mockito.mock(IssuerSignedItem.class);
        when(mockItem2.encode()).thenReturn(new byte[]{0x03, 0x04});

        List<IssuerSignedItem> items1 = new ArrayList<>();
        items1.add(mockItem1);
        List<IssuerSignedItem> items2 = new ArrayList<>();
        items2.add(mockItem2);

        singleNamespace.put("namespace1", items1);
        multipleNamespaces.put("namespace1", items1);
        multipleNamespaces.put("namespace2", items2);

        Document singleDoc = new TestDocument(singleNamespace);
        Document multiDoc = new TestDocument(multipleNamespaces);

        // Act
        byte[] singleResult = singleDoc.encodeNamespaces();
        byte[] multiResult = multiDoc.encodeNamespaces();

        // Assert
        assertTrue(multiResult.length > singleResult.length, "Multiple namespaces should produce larger result");
    }

    @Test
    @DisplayName("generateDigests with multiple items produces different result than single item")
    void generateDigests_multipleItems_producesDifferentResult() throws NoSuchAlgorithmException {
        // Arrange
        Map<String, List<IssuerSignedItem>> singleItem = new HashMap<>();
        Map<String, List<IssuerSignedItem>> multipleItems = new HashMap<>();

        IssuerSignedItem mockItem1 = Mockito.mock(IssuerSignedItem.class);
        when(mockItem1.encode()).thenReturn(new byte[]{0x01, 0x02});
        when(mockItem1.getDigestId()).thenReturn(1);
        when(mockItem1.fromByteString(Mockito.any())).thenReturn(new byte[]{0x05, 0x06});

        IssuerSignedItem mockItem2 = Mockito.mock(IssuerSignedItem.class);
        when(mockItem2.encode()).thenReturn(new byte[]{0x03, 0x04});
        when(mockItem2.getDigestId()).thenReturn(2);
        when(mockItem2.fromByteString(Mockito.any())).thenReturn(new byte[]{0x07, 0x08});

        List<IssuerSignedItem> singleList = new ArrayList<>();
        singleList.add(mockItem1);
        List<IssuerSignedItem> multiList = new ArrayList<>();
        multiList.add(mockItem1);
        multiList.add(mockItem2);

        singleItem.put("namespace", singleList);
        multipleItems.put("namespace", multiList);

        Document singleDoc = new TestDocument(singleItem);
        Document multiDoc = new TestDocument(multipleItems);

        // Act
        byte[] singleResult = singleDoc.generateDigests(DigestAlgorithm.SHA256);
        byte[] multiResult = multiDoc.generateDigests(DigestAlgorithm.SHA256);

        // Assert
        assertTrue(multiResult.length > singleResult.length, "Multiple items should produce larger result");
    }

    // Concrete implementation of the abstract Document class for testing
    private static class TestDocument extends Document {
        TestDocument(Map<String, List<IssuerSignedItem>> namespaceItems) {
            super(namespaceItems, "DOCTYPE");
        }
    }
}
