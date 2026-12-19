package fr.but.bibliotheque.data.backup;

import android.content.ContentResolver;
import android.net.Uri;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.async.TaskRunner;
import fr.but.bibliotheque.data.backup.dto.BackupFile;
import fr.but.bibliotheque.data.backup.dto.BackupSeries;
import fr.but.bibliotheque.data.local.AppDatabase;
import fr.but.bibliotheque.data.local.EntityMapper;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/** {@link BackupRepository} writing the library as a JSON file. */
public class JsonBackupRepository implements BackupRepository {

    private final ContentResolver contentResolver;
    private final AppDatabase database;
    private final TaskRunner taskRunner;
    private final BackupMapper mapper = new BackupMapper();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Creates the repository.
     *
     * @param contentResolver opens the files chosen by the user
     * @param database the library database
     * @param taskRunner runs the work off the main thread
     */
    public JsonBackupRepository(ContentResolver contentResolver, AppDatabase database,
            TaskRunner taskRunner) {
        this.contentResolver = contentResolver;
        this.database = database;
        this.taskRunner = taskRunner;
    }

    @Override
    public void exportTo(Uri destination, ResultCallback<Integer> callback) {
        taskRunner.run(() -> export(destination), callback);
    }

    @Override
    public void importFrom(Uri source, ResultCallback<Integer> callback) {
        taskRunner.run(() -> importFile(source), callback);
    }

    private int export(Uri destination) throws IOException {
        List<SeriesWithVolumes> library =
                EntityMapper.toDomainList(database.seriesDao().findAllWithVolumes());
        BackupFile file = new BackupFile();
        file.setSeries(library.stream().map(mapper::toBackup).collect(Collectors.toList()));
        try (OutputStream output = open(contentResolver.openOutputStream(destination));
                Writer writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
            gson.toJson(file, writer);
        }
        return library.size();
    }

    private int importFile(Uri source) throws IOException, InvalidBackupException {
        BackupFile file = read(source);
        if (file.getFormatVersion() > BackupFile.CURRENT_FORMAT_VERSION) {
            throw new InvalidBackupException("Unsupported format " + file.getFormatVersion(),
                    null);
        }
        replaceLibrary(file.getSeries());
        return file.getSeries().size();
    }

    private BackupFile read(Uri source) throws IOException, InvalidBackupException {
        try (InputStream input = open(contentResolver.openInputStream(source));
                Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            BackupFile file = gson.fromJson(reader, BackupFile.class);
            if (file == null) {
                throw new InvalidBackupException("Empty file", null);
            }
            return file;
        } catch (JsonParseException notJson) {
            throw new InvalidBackupException("Not a library file", notJson);
        }
    }

    /** Converts everything first so that a wrong file leaves the current library untouched. */
    private void replaceLibrary(List<BackupSeries> backups) throws InvalidBackupException {
        for (BackupSeries backup : backups) {
            mapper.toSeries(backup);
            mapper.toVolumes(backup, Series.NO_ID);
        }
        database.runInTransaction(() -> {
            database.seriesDao().deleteAll();
            for (BackupSeries backup : backups) {
                insert(backup);
            }
            return backups.size();
        });
    }

    private void insert(BackupSeries backup) throws InvalidBackupException {
        Series series = mapper.toSeries(backup);
        long seriesId = database.seriesDao().insert(EntityMapper.toEntity(series));
        List<Volume> volumes = mapper.toVolumes(backup, seriesId);
        database.volumeDao().insertAll(volumes.stream().map(EntityMapper::toEntity)
                .collect(Collectors.toList()));
    }

    private static <T> T open(T stream) throws FileNotFoundException {
        if (stream == null) {
            throw new FileNotFoundException("The selected file cannot be opened");
        }
        return stream;
    }
}
