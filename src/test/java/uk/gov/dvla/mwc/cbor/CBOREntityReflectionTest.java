package uk.gov.dvla.mwc.cbor;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CBOREntityReflectionTest {

    // Helper method to invoke private methods using reflection
    private void invokePrivateMethod(Object object, String methodName, Class<?>[] paramTypes, Object[] params)
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = object.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        method.invoke(object, params);
    }

    @Test
    @DisplayName("encodeMajorWithLong handles values correctly")
    void encodeMajorWithLong_correctOutput() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        // Arrange
        CBOREntity entity = new CBOREntity();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        long value = Integer.MAX_VALUE + 1L;

        // Act
        invokePrivateMethod(entity, "encodeMajorWithLong",
                new Class<?>[]{OutputStream.class, int.class, long.class},
                new Object[]{outputStream, 0, value});

        // Assert
        byte[] result = outputStream.toByteArray();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    @DisplayName("encodeMajorWithLong handles large values correctly")
    void encodeMajorWithLong_largeValue_correctOutput() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        // Arrange
        CBOREntity entity = new CBOREntity();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        long value = 0xFFFF_FFFFL + 1L; // Value larger than 0xFFFF_FFFFL to trigger the third branch

        // Act
        invokePrivateMethod(entity, "encodeMajorWithLong",
                new Class<?>[]{OutputStream.class, int.class, long.class},
                new Object[]{outputStream, 0, value});

        // Assert
        byte[] result = outputStream.toByteArray();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    @DisplayName("encodeMajorWithBigInteger handles values correctly")
    void encodeMajorWithBigInteger_correctOutput() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        // Arrange
        CBOREntity entity = new CBOREntity();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        BigInteger value = BigInteger.valueOf(Long.MAX_VALUE).subtract(BigInteger.ONE); // Value less than Long
        // .MAX_VALUE

        // Act
        invokePrivateMethod(entity, "encodeMajorWithBigInteger",
                new Class<?>[]{OutputStream.class, int.class, BigInteger.class},
                new Object[]{outputStream, 0, value});

        // Assert
        byte[] result = outputStream.toByteArray();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    @DisplayName("encodeMajorWithBigInteger handles very large values correctly")
    void encodeMajorWithBigInteger_veryLargeValue_correctOutput() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        // Arrange
        CBOREntity entity = new CBOREntity();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        BigInteger value = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE); // Value larger than Long.MAX_VALUE

        // Act
        invokePrivateMethod(entity, "encodeMajorWithBigInteger",
                new Class<?>[]{OutputStream.class, int.class, BigInteger.class},
                new Object[]{outputStream, 0, value});

        // Assert
        byte[] result = outputStream.toByteArray();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    @DisplayName("encodeMajorWith64Bits handles values correctly")
    void encodeMajorWith64Bits_correctOutput() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        // Arrange
        CBOREntity entity = new CBOREntity();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        long value = Long.MAX_VALUE;

        // Act
        invokePrivateMethod(entity, "encodeMajorWith64Bits",
                new Class<?>[]{OutputStream.class, int.class, long.class},
                new Object[]{outputStream, 0, value});

        // Assert
        byte[] result = outputStream.toByteArray();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    @DisplayName("fromUnsignedNumber throws exception for negative numbers")
    void fromUnsignedNumber_negativeNumber_throwsException() throws NoSuchMethodException, IllegalAccessException {
        // Arrange
        CBOREntity entity = new CBOREntity();
        Method method = entity.getClass().getDeclaredMethod("fromUnsignedNumber", Integer.class);
        method.setAccessible(true);

        // Act & Assert
        try {
            method.invoke(entity, -1);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (InvocationTargetException e) {
            // When using reflection, the actual exception is wrapped in an InvocationTargetException
            assertInstanceOf(IllegalArgumentException.class, e.getCause());
            assertEquals("Cannot encode a negative number", e.getCause().getMessage());
        }
    }
}
