package fr.but.bibliotheque.domain.exception;

/** Raised when a series would contain two volumes with the same number. */
public class DuplicateVolumeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param number the duplicated volume number
     * @param cause the underlying storage error
     */
    public DuplicateVolumeException(int number, Throwable cause) {
        super("Volume " + number + " already exists in this series", cause);
    }
}
