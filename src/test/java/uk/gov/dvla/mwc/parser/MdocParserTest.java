package uk.gov.dvla.mwc.parser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import uk.gov.dvla.mwc.cbor.DataValue;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.documents.builders.TestDocumentBuilder;

class MdocParserTest {

    @Test
    void parseHex() {
        MdocParser parsed = MdocParser.parseHex("190400");
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("UNSIGNED", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals(1024, parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parseBase64() {
        MdocParser parsed = MdocParser.parseBase64("bEhlbGxvIFdvcmxkIQ==");
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("STRING", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals("Hello World!", parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parse_postitiveInteger() {
        DataValue dataValue = new DataValue(Integer.MAX_VALUE);
        byte[] output = dataValue.toCBOR();

        MdocParser parsed = MdocParser.parse(output);
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("UNSIGNED", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals(2147483647, parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parse_negativeInteger() {
        DataValue dataValue = new DataValue(Integer.MIN_VALUE);
        byte[] output = dataValue.toCBOR();

        MdocParser parsed = MdocParser.parse(output);
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("SIGNED", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals(-2147483648, parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parse_byteString() {
        DataValue dataValue = new DataValue(new byte[]{0x01, 0x02, 0x03});
        byte[] output = dataValue.toCBOR();

        MdocParser parsed = MdocParser.parse(output);
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("BYTESTRING", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertArrayEquals(new byte[]{0x01, 0x02, 0x03},
                (byte[]) parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parse_string() {
        DataValue dataValue = new DataValue("Hello World!");
        byte[] output = dataValue.toCBOR();

        MdocParser parsed = MdocParser.parse(output);
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("STRING", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals("Hello World!", parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parse_date() {
        DataValue dataValue = new DataValue(LocalDate.parse("2025-04-08"));
        byte[] output = dataValue.toCBOR();

        MdocParser parsed = MdocParser.parse(output);
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("TAG:1004", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals(LocalDate.parse("2025-04-08"), parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parse_dateTime() {
        DataValue dataValue = new DataValue(LocalDateTime.parse("2025-04-08T21:45:26"));
        byte[] output = dataValue.toCBOR();

        MdocParser parsed = MdocParser.parse(output);
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("TAG:0", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals(OffsetDateTime.parse("2025-04-08T21:45:26Z"),
                parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    static Stream<Arguments> booleanTestData() {
        return Stream.of(
                Arguments.of(new byte[]{-12}, false),
                Arguments.of(new byte[]{-11}, true),
                Arguments.of(new byte[]{-10}, null)
        );
    }

    @ParameterizedTest
    @MethodSource("booleanTestData")
    void parse_boolean(byte[] encoded, Boolean expected) {

        MdocParser parsed = MdocParser.parse(encoded);
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("BOOLEAN", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals(expected, parsedOutput.entrySet().stream().toList().getFirst().getValue());
    }

    @Test
    void parse_namespaces() {
        TestDocumentBuilder builder = new TestDocumentBuilder();
        LocalDate date = LocalDate.now(ZoneOffset.UTC);
        builder.testAddIssuerSignedItem("test.namespace", "testIdentifier", "Hello");
        builder.testAddIssuerSignedItem("test.namespace2", "testIdentifier1", date);
        builder.testAddIssuerSignedItem("test.namespace2", "testIdentifier2", 123);
        builder.testPopulateDigests();
        Document document = builder.build();

        MdocParser parsed = MdocParser.parse(document.encodeNamespaces());
        Map<String, Object> parsedOutput = parsed.getParsedMdoc();

        assertEquals(1, parsedOutput.size());
        assertEquals("MAP", parsedOutput.entrySet().stream().toList().getFirst().getKey());
        assertEquals(1, ((Object[]) parsed.findValueByKey("test.namespace")).length);
        assertEquals("Hello", parsed.findValueByKey("testIdentifier"));

        assertEquals(2, ((Object[]) parsed.findValueByKey("test.namespace2")).length);
        assertEquals(date, parsed.findValueByKey("testIdentifier1"));
        assertEquals(123, parsed.findValueByKey("testIdentifier2"));
    }
}
