package fr.but.bibliotheque.data.image;

import android.net.Uri;
import fr.but.bibliotheque.data.async.ResultCallback;

/** Keeps a copy of the cover pictures chosen in the gallery (requirement F06). */
public interface CoverImageStore {

    /**
     * Copies a picture into the private storage of the application, so that it stays
     * available even if the original is deleted from the gallery.
     *
     * @param source the picture chosen by the user
     * @param callback receives the address of the copy
     */
    void importImage(Uri source, ResultCallback<String> callback);
}
