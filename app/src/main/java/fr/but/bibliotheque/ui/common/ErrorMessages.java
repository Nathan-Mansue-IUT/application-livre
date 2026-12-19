package fr.but.bibliotheque.ui.common;

import androidx.annotation.StringRes;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.data.backup.InvalidBackupException;
import fr.but.bibliotheque.data.remote.MetadataUnavailableException;
import fr.but.bibliotheque.domain.exception.DuplicateVolumeException;
import java.io.IOException;

/** Translates technical errors into clear messages for the user. */
public final class ErrorMessages {

    private ErrorMessages() {
    }

    /**
     * Picks the message describing an error.
     *
     * @param error the error raised by a repository
     * @return the string resource to show
     */
    @StringRes
    public static int forError(Exception error) {
        if (error instanceof DuplicateVolumeException) {
            return R.string.error_duplicate_volume;
        }
        if (error instanceof MetadataUnavailableException) {
            return R.string.error_network;
        }
        if (error instanceof InvalidBackupException) {
            return R.string.error_invalid_backup;
        }
        if (error instanceof IOException) {
            return R.string.error_file;
        }
        return R.string.error_generic;
    }
}
