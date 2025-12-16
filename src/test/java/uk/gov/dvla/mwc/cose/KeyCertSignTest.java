package uk.gov.dvla.mwc.cose;

import java.lang.reflect.Field;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.enums.EllipticCurves;

class KeyCertSignTest {

    private ECPrivateKey mockECPrivateKey;
    private X509Certificate mockCertificate;
    private PubKey mockPubKey;
    private Signature mockSignature;
    private byte[] sigStructure;
    private byte[] originalSignature;
    private byte[] convertedSignature;

    @BeforeEach
    void setUp() {
        // Set up mocks
        mockECPrivateKey = mock(ECPrivateKey.class);
        ECPublicKey mockPublicKey = Mockito.mock(ECPublicKey.class);
        mockCertificate = Mockito.mock(X509Certificate.class);
        when(mockCertificate.getPublicKey()).thenReturn(mockPublicKey);
        mockPubKey = mock(PubKey.class);
        mockSignature = mock(Signature.class);

        // Set up test data
        sigStructure = new byte[]{1, 2, 3, 4, 5};
        originalSignature = new byte[]{10, 20, 30, 40, 50};
        convertedSignature = new byte[]{(byte) 100, (byte) 110, (byte) 120, (byte) 130, (byte) 140};

        // Mock signature algorithm
        when(mockCertificate.getSigAlgName()).thenReturn("SHA256withECDSA");
    }

    @Test
    void signSigStructure_withP256Curve_shouldConvertSignatureWith32ByteCoordinates()
            throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(true);
        when(mockPubKey.getCurveType()).thenReturn(EllipticCurves.P256);

        // Create KeyCert instance
        KeyCert keyCert = new KeyCert(mockECPrivateKey, mockCertificate);

        // Use reflection to replace the pubKey field
        Field pubKeyField = KeyCert.class.getDeclaredField("pubKey");
        pubKeyField.setAccessible(true);
        pubKeyField.set(keyCert, mockPubKey);

        try (MockedStatic<Signature> signatureMock = mockStatic(Signature.class);
             MockedStatic<ASN1Converter> asn1ConverterMock = mockStatic(ASN1Converter.class)) {

            signatureMock.when(() -> Signature.getInstance(anyString(), eq("BC"))).thenReturn(mockSignature);
            when(mockSignature.sign()).thenReturn(originalSignature);
            asn1ConverterMock.when(() -> ASN1Converter.convert(originalSignature, 32)).thenReturn(convertedSignature);

            // Act
            byte[] result = keyCert.signSigStructure(sigStructure);

            // Assert
            assertArrayEquals(convertedSignature, result);
            verify(mockPubKey).isEC2();
            verify(mockPubKey).getCurveType();
            asn1ConverterMock.verify(() -> ASN1Converter.convert(originalSignature, 32));
        }
    }

    @Test
    void signSigStructure_withP384Curve_shouldConvertSignatureWith48ByteCoordinates()
            throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(true);
        when(mockPubKey.getCurveType()).thenReturn(EllipticCurves.P384);

        // Create KeyCert instance
        KeyCert keyCert = new KeyCert(mockECPrivateKey, mockCertificate);

        // Use reflection to replace the pubKey field
        Field pubKeyField = KeyCert.class.getDeclaredField("pubKey");
        pubKeyField.setAccessible(true);
        pubKeyField.set(keyCert, mockPubKey);

        try (MockedStatic<Signature> signatureMock = mockStatic(Signature.class);
             MockedStatic<ASN1Converter> asn1ConverterMock = mockStatic(ASN1Converter.class)) {

            signatureMock.when(() -> Signature.getInstance(anyString(), eq("BC"))).thenReturn(mockSignature);
            when(mockSignature.sign()).thenReturn(originalSignature);
            asn1ConverterMock.when(() -> ASN1Converter.convert(originalSignature, 48)).thenReturn(convertedSignature);

            // Act
            byte[] result = keyCert.signSigStructure(sigStructure);

            // Assert
            assertArrayEquals(convertedSignature, result);
            verify(mockPubKey).isEC2();
            verify(mockPubKey).getCurveType();
            asn1ConverterMock.verify(() -> ASN1Converter.convert(originalSignature, 48));
        }
    }

    @Test
    void signSigStructure_withP521Curve_shouldConvertSignatureWith66ByteCoordinates()
            throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(true);
        when(mockPubKey.getCurveType()).thenReturn(EllipticCurves.P521);

        // Create KeyCert instance
        KeyCert keyCert = new KeyCert(mockECPrivateKey, mockCertificate);

        // Use reflection to replace the pubKey field
        Field pubKeyField = KeyCert.class.getDeclaredField("pubKey");
        pubKeyField.setAccessible(true);
        pubKeyField.set(keyCert, mockPubKey);

        try (MockedStatic<Signature> signatureMock = mockStatic(Signature.class);
             MockedStatic<ASN1Converter> asn1ConverterMock = mockStatic(ASN1Converter.class)) {

            signatureMock.when(() -> Signature.getInstance(anyString(), eq("BC"))).thenReturn(mockSignature);
            when(mockSignature.sign()).thenReturn(originalSignature);
            asn1ConverterMock.when(() -> ASN1Converter.convert(originalSignature, 66)).thenReturn(convertedSignature);

            // Act
            byte[] result = keyCert.signSigStructure(sigStructure);

            // Assert
            assertArrayEquals(convertedSignature, result);
            verify(mockPubKey).isEC2();
            verify(mockPubKey).getCurveType();
            asn1ConverterMock.verify(() -> ASN1Converter.convert(originalSignature, 66));
        }
    }

    @Test
    void signSigStructure_withNonEC2Key_shouldReturnOriginalSignature()
            throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(false);

        // Create KeyCert instance
        KeyCert keyCert = new KeyCert(mockECPrivateKey, mockCertificate);

        // Use reflection to replace the pubKey field
        Field pubKeyField = KeyCert.class.getDeclaredField("pubKey");
        pubKeyField.setAccessible(true);
        pubKeyField.set(keyCert, mockPubKey);

        try (MockedStatic<Signature> signatureMock = mockStatic(Signature.class);
             MockedStatic<ASN1Converter> asn1ConverterMock = mockStatic(ASN1Converter.class)) {

            signatureMock.when(() -> Signature.getInstance(anyString(), eq("BC"))).thenReturn(mockSignature);
            when(mockSignature.sign()).thenReturn(originalSignature);

            // Act
            byte[] result = keyCert.signSigStructure(sigStructure);

            // Assert
            assertSame(originalSignature, result);
            verify(mockPubKey).isEC2();
            verify(mockPubKey, never()).getCurveType();
            asn1ConverterMock.verify(() -> ASN1Converter.convert(any(), anyInt()), never());
        }
    }

    @Test
    void signSigStructure_withUnsupportedCurve_shouldReturnOriginalSignature()
            throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(true);
        when(mockPubKey.getCurveType()).thenReturn(EllipticCurves.X25519); // Unsupported curve

        // Create KeyCert instance
        KeyCert keyCert = new KeyCert(mockECPrivateKey, mockCertificate);

        // Use reflection to replace the pubKey field
        Field pubKeyField = KeyCert.class.getDeclaredField("pubKey");
        pubKeyField.setAccessible(true);
        pubKeyField.set(keyCert, mockPubKey);

        try (MockedStatic<Signature> signatureMock = mockStatic(Signature.class);
             MockedStatic<ASN1Converter> asn1ConverterMock = mockStatic(ASN1Converter.class)) {

            signatureMock.when(() -> Signature.getInstance(anyString(), eq("BC"))).thenReturn(mockSignature);
            when(mockSignature.sign()).thenReturn(originalSignature);

            // Act
            byte[] result = keyCert.signSigStructure(sigStructure);

            // Assert
            assertSame(originalSignature, result);
            verify(mockPubKey).isEC2();
            verify(mockPubKey).getCurveType();
            asn1ConverterMock.verify(() -> ASN1Converter.convert(any(), anyInt()), never());
        }
    }

    @Test
    void signSigStructure_shouldInitializeSignatureCorrectly()
            throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(false);

        // Create KeyCert instance
        KeyCert keyCert = new KeyCert(mockECPrivateKey, mockCertificate);

        // Use reflection to replace the pubKey field
        Field pubKeyField = KeyCert.class.getDeclaredField("pubKey");
        pubKeyField.setAccessible(true);
        pubKeyField.set(keyCert, mockPubKey);

        try (MockedStatic<Signature> signatureMock = mockStatic(Signature.class)) {
            signatureMock.when(() -> Signature.getInstance(anyString(), eq("BC"))).thenReturn(mockSignature);
            when(mockSignature.sign()).thenReturn(originalSignature);

            // Act
            keyCert.signSigStructure(sigStructure);

            // Assert
            verify(mockSignature).initSign(mockECPrivateKey);
            verify(mockSignature).update(sigStructure);
            verify(mockSignature).sign();
        }
    }

    @Test
    void signSigStructure_shouldThrowWithoutPrivateKey() {
        // Arrange
        // Create KeyCert instance
        KeyCert keyCert = new KeyCert(mockCertificate);

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> keyCert.signSigStructure(sigStructure));
        assertEquals("Cannot sign without a private key", exception.getMessage());
    }

    @Test
    void getAlgorithm_shouldReturnCertificateSignatureAlgorithm() {
        // Arrange
        KeyCert keyCert = new KeyCert(mockECPrivateKey, mockCertificate);

        // Act
        String algorithm = keyCert.getAlgorithm();

        // Assert
        assertEquals("SHA256withECDSA", algorithm);
        verify(mockCertificate).getSigAlgName();
    }
}
