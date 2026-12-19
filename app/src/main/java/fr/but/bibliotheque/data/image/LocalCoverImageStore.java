package fr.but.bibliotheque.data.image;

import android.content.ContentResolver;
import android.net.Uri;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.async.TaskRunner;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/** {@link CoverImageStore} writing the pictures in the application files directory. */
public class LocalCoverImageStore implements CoverImageStore {

    private static final String COVERS_DIRECTORY = "covers";
    private static final String EXTENSION = ".jpg";
    private static final int BUFFER_SIZE = 8192;

    private final ContentResolver contentResolver;
    private final File coversDirectory;
    private final TaskRunner taskRunner;

    /**
     * Creates the store.
     *
     * @param contentResolver reads the pictures chosen by the user
     * @param filesDirectory the private files directory of the application
     * @param taskRunner runs the copy off the main thread
     */
    public LocalCoverImageStore(ContentResolver contentResolver, File filesDirectory,
            TaskRunner taskRunner) {
        this.contentResolver = contentResolver;
        this.coversDirectory = new File(filesDirectory, COVERS_DIRECTORY);
        this.taskRunner = taskRunner;
    }

    @Override
    public void importImage(Uri source, ResultCallback<String> callback) {
        taskRunner.run(() -> copy(source), callback);
    }

    private String copy(Uri source) throws IOException {
        if (!coversDirectory.isDirectory() && !coversDirectory.mkdirs()) {
            throw new IOException("Cannot create " + coversDirectory);
        }
        File target = new File(coversDirectory, UUID.randomUUID() + EXTENSION);
        InputStream opened = contentResolver.openInputStream(source);
        if (opened == null) {
            throw new FileNotFoundException("The selected picture cannot be opened");
        }
        try (InputStream input = opened; OutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }
        }
        return Uri.fromFile(target).toString();
    }
}
