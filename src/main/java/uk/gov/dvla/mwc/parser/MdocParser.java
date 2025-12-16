package uk.gov.dvla.mwc.parser;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import uk.gov.dvla.mwc.cbor.ByteConversion;
import uk.gov.dvla.mwc.enums.CBORTag;
import uk.gov.dvla.mwc.enums.CBORType;

public final class MdocParser {
    private final HashMap<String, Object> parsedMdoc = new HashMap<>();
    private final byte[] allData;
    private int offset;

    private MdocParser(CBORHeader header, byte[] mdoc) {
        this.allData = mdoc;
        this.offset = header.bytesConsumed;
        CBORType headerType = CBORType.fromValue(header.majorType);
        String key = headerType.toString();
        if (headerType == CBORType.TAG) {
            key += ":" + header.length;
        }
        parsedMdoc.put(key, parseItem(header));
    }

    public static MdocParser parse(byte[] mdoc) {
        CBORHeader header = getHeader(mdoc);
        return new MdocParser(header, mdoc);
    }

    public static MdocParser parseHex(String mdoc) {
        return parse(ByteConversion.fromHex(mdoc));
    }

    public static MdocParser parseBase64(String mdoc) {
        return parse(ByteConversion.fromBase64(mdoc));
    }

    public Map<String, Object> getParsedMdoc() {
        return (Map<String, Object>) parsedMdoc.clone();
    }

    public Object findValueByKey(Object searchKey) {
        return searchInObject(parsedMdoc, searchKey);
    }

    private Object searchInObject(Object obj, Object searchKey) {
        if (obj instanceof Map<?, ?> map) {
            return searchInMap(map, searchKey);
        }
        if (obj instanceof Object[] array) {
            return searchInArray(array, searchKey);
        }
        return null;
    }

    private Object searchInMap(Map<?, ?> map, Object searchKey) {
        if (map.containsKey(searchKey)) {
            return map.get(searchKey);
        }

        Object elementValue = getElementValue(map, searchKey);
        if (elementValue != null) {
            return elementValue;
        }

        return searchMapValues(map, searchKey);
    }

    private Object getElementValue(Map<?, ?> map, Object searchKey) {
        return map.containsKey("elementIdentifier") && searchKey.equals(map.get("elementIdentifier"))
                ? map.get("elementValue")
                : null;
    }

    private Object searchMapValues(Map<?, ?> map, Object searchKey) {
        for (Object value : map.values()) {
            Object result = searchInObject(value, searchKey);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private Object searchInArray(Object[] array, Object searchKey) {
        for (Object item : array) {
            Object result = searchInObject(item, searchKey);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private Object parseItem(CBORHeader header) {
        CBORType type = CBORType.fromValue(header.majorType);
        return switch (type) {
            case UNSIGNED -> parseUnsignedInteger(header);
            case SIGNED -> parseSignedInteger(header);
            case BYTESTRING -> parseByteString(header);
            case STRING -> parseString(header);
            case ARRAY -> parseArray(header);
            case MAP -> parseMap(header);
            case TAG -> parseTag(header);
            case BOOLEAN -> parseBoolean(header);
        };
    }

    private Object parseArray(CBORHeader header) {
        Object[] array = new Object[header.length];

        for (int i = 0; i < header.length; i++) {
            CBORHeader itemHeader = getHeader(Arrays.copyOfRange(allData, offset, allData.length));
            offset += itemHeader.bytesConsumed;
            array[i] = parseItem(itemHeader);
        }

        // Convert to a typed array if all elements are of the same type
        return convertToTypedArray(array);
    }

    @SuppressWarnings("unchecked")
    private <T> Object convertToTypedArray(Object[] array) {
        if (array.length == 0) {
            return array;
        }

        Class<?> firstType = array[0].getClass();
        boolean allSameType = Arrays.stream(array).allMatch(firstType::isInstance);

        if (allSameType) {
            return Arrays.copyOf(array, array.length,
                    (Class<? extends T[]>) java.lang.reflect.Array.newInstance(firstType, 0).getClass());
        }

        return array;
    }

    private Map<Object, Object> parseMap(CBORHeader header) {
        Map<Object, Object> map = new HashMap<>();

        for (int i = 0; i < header.length; i++) {
            // Parse key
            CBORHeader keyHeader = getHeader(Arrays.copyOfRange(allData, offset, allData.length));
            offset += keyHeader.bytesConsumed;
            Object key = parseItem(keyHeader);

            // Parse value
            CBORHeader valueHeader = getHeader(Arrays.copyOfRange(allData, offset, allData.length));
            offset += valueHeader.bytesConsumed;
            Object value = parseItem(valueHeader);

            map.put(key, value);
        }

        return map;
    }

    private byte[] parseByteString(CBORHeader header) {
        byte[] result = Arrays.copyOfRange(allData, offset, offset + header.length);
        offset += header.length;
        return result;
    }

    private String parseString(CBORHeader header) {
        String result = new String(Arrays.copyOfRange(allData, offset, offset + header.length), StandardCharsets.UTF_8);
        offset += header.length;
        return result;
    }

    private Integer parseSignedInteger(CBORHeader header) {
        Integer unsignedValue = parseUnsignedInteger(header);
        return -1 - unsignedValue;
    }

    private Integer parseUnsignedInteger(CBORHeader header) {
        return BigInteger.valueOf(header.length).intValue();
    }

    private Boolean parseBoolean(CBORHeader header) {
        return switch (header.length) {
            case 20 -> false;
            case 21 -> true;
            case 22 -> null;
            default -> throw new IllegalStateException("Unexpected value: " + header.length);
        };
    }

    private Object parseTag(CBORHeader header) {
        CBORTag tag = CBORTag.fromValue(header.length);
        CBORHeader innerHeader = getHeader(Arrays.copyOfRange(allData, offset, allData.length));
        offset += innerHeader.bytesConsumed;
        Object innerValue = parseItem(innerHeader);

        return switch (tag) {
            case T_DATE -> OffsetDateTime.parse(innerValue.toString());
            case FULL_DATE -> LocalDate.parse(innerValue.toString());
            case DATA_ITEM -> {
                byte[] embeddedData = (byte[]) innerValue;
                MdocParser embeddedParser = parse(embeddedData);
                yield embeddedParser.getParsedMdoc().values().iterator().next();
            }
            default -> innerValue;
        };
    }

    private static CBORHeader getHeader(byte[] data) {
        int offset = 0;
        int firstByte = data[offset] & 0xFF;
        int majorType = (firstByte >> 5) & 0x07;  // Extract top 3 bits
        int additionalInfo = firstByte & 0x1F;    // Extract bottom 5 bits

        int length;
        int bytesConsumed = 1;

        if (additionalInfo < 24) {
            length = additionalInfo;
        } else if (additionalInfo == 24) {
            length = data[offset + 1] & 0xFF;
            bytesConsumed = 2;
        } else if (additionalInfo == 25) {
            length = ((data[offset + 1] & 0xFF) << 8) | (data[offset + 2] & 0xFF);
            bytesConsumed = 3;
        } else if (additionalInfo == 26) {
            length = ((data[offset + 1] & 0xFF) << 24)
                    | ((data[offset + 2] & 0xFF) << 16)
                    | ((data[offset + 3] & 0xFF) << 8)
                    | (data[offset + 4] & 0xFF);
            bytesConsumed = 5;
        } else {
            throw new IllegalArgumentException("Unsupported additional info: " + additionalInfo);
        }

        return new CBORHeader(majorType, length, bytesConsumed);
    }

    private static class CBORHeader {
        final int majorType;
        final int length;
        final int bytesConsumed;

        CBORHeader(int majorType, int length, int bytesConsumed) {
            this.majorType = majorType;
            this.length = length;
            this.bytesConsumed = bytesConsumed;
        }
    }
}
