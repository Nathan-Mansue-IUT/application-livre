package fr.but.bibliotheque.data.backup;

import android.net.Uri;
import fr.but.bibliotheque.data.async.ResultCallback;

/** Exports the library to a file and imports it back (requirements F41 and F42). */
public interface BackupRepository {

    /**
     * Writes the whole library.
     *
     * @param destination the file chosen by the user
     * @param callback receives the number of exported series
     */
    void exportTo(Uri destination, ResultCallback<Integer> callback);

    /**
     * Replaces the whole library by the content of a file exported earlier.
     *
     * @param source the file chosen by the user
     * @param callback receives the number of imported series, or an
     *     {@link InvalidBackupException} if the file cannot be read
     */
    void importFrom(Uri source, ResultCallback<Integer> callback);
}
