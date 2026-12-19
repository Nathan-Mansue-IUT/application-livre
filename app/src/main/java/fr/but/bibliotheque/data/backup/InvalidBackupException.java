package fr.but.bibliotheque.data.backup;

/** Raised when an import file is not a library exported by this application. */
public class InvalidBackupException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what is wrong with the file
     * @param cause the underlying error, may be {@code null}
     */
    public InvalidBackupException(String message, Throwable cause) {
        super(message, cause);
    }
}
