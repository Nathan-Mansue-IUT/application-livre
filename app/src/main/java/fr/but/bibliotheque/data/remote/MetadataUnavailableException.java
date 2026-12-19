package fr.but.bibliotheque.data.remote;

/** Raised when the book catalogue cannot be reached (no network, server error...). */
public class MetadataUnavailableException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what went wrong
     * @param cause the underlying error, may be {@code null}
     */
    public MetadataUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
