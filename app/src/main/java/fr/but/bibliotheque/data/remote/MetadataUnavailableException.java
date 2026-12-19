package fr.but.bibliotheque.data.remote;

/** Raised when a book catalogue cannot answer (no network, quota exceeded, server error...). */
public class MetadataUnavailableException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Why the catalogue could not answer, so that the user gets the right message. */
    public enum Reason {
        /** The device could not reach the catalogue: no or broken connection. */
        NO_NETWORK,
        /** The catalogue answered with an error, for example a request quota exceeded. */
        SERVICE_UNAVAILABLE
    }

    private final Reason reason;

    /**
     * Creates the exception.
     *
     * @param reason why the catalogue could not answer
     * @param message technical details, for the logs
     * @param cause the underlying error, may be {@code null}
     */
    public MetadataUnavailableException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
