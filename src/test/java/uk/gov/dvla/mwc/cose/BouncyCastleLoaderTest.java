package uk.gov.dvla.mwc.cose;

import java.lang.reflect.Field;
import java.security.Security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

class BouncyCastleLoaderTest {

    BouncyCastleLoader loader;
    Field bouncyCastleLoadedField;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        // Arrange
        loader = BouncyCastleLoader.getInstance();

        // Reset the static field to false for testing
        bouncyCastleLoadedField = BouncyCastleLoader.class.getDeclaredField("bouncyCastleLoaded");
        bouncyCastleLoadedField.setAccessible(true);
        bouncyCastleLoadedField.set(loader, false);
    }

    @Test
    void ensureBouncyCastleLoaded_shouldSetBouncyCastleLoadedToTrue() throws IllegalAccessException {
        // Arrange & Act
        loader.ensureBouncyCastleLoaded();

        // Assert
        assertTrue((boolean) bouncyCastleLoadedField.get(loader), "bouncyCastleLoaded should be true");

        // Verify that Security.setProperty was called with the correct parameters
        assertNotNull(Security.getProperty("crypto.policy"), "crypto.policy should be set");
    }

    @Test
    void ensureBouncyCastleLoaded_whenAlreadyLoaded_shouldNotReloadProvider() {
        // Arrange
        try (MockedStatic<Security> dummyStatic = Mockito.mockStatic(Security.class)) {
            loader.ensureBouncyCastleLoaded();
            dummyStatic.when(() -> Security.addProvider(any())).thenReturn(1);

            dummyStatic.verify(() -> Security.addProvider(any()), times(1));

        }
        try (MockedStatic<Security> dummyStatic = Mockito.mockStatic(Security.class)) {
            BouncyCastleLoader loader2 = BouncyCastleLoader.getInstance();

            // Act
            loader2.ensureBouncyCastleLoaded();

            dummyStatic.verify(() -> Security.addProvider(any()), never());
        }
    }
}
