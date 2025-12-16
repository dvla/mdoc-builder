package uk.gov.dvla.mwc.exceptions;

/**
 * Exception thrown when validation of data fails.
 * This is a runtime exception used throughout the application to indicate validation errors.
 */
public class ValidationException extends RuntimeException {

    /**
     * Constructs a new ValidationException with the specified detail message.
     *
     * @param message The detail message (which is saved for later retrieval by the getMessage() method)
     */
    public ValidationException(final String message) {
        super(message);
    }
}
