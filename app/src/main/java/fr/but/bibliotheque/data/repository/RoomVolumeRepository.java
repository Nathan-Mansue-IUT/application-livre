package fr.but.bibliotheque.data.repository;

import android.database.sqlite.SQLiteConstraintException;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.async.TaskRunner;
import fr.but.bibliotheque.data.local.AppDatabase;
import fr.but.bibliotheque.data.local.EntityMapper;
import fr.but.bibliotheque.data.local.dao.VolumeDao;
import fr.but.bibliotheque.domain.exception.DuplicateVolumeException;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.Optional;

/** {@link VolumeRepository} backed by the Room database. */
public class RoomVolumeRepository implements VolumeRepository {

    private final AppDatabase database;
    private final VolumeDao volumeDao;
    private final TaskRunner taskRunner;

    /**
     * Creates the repository.
     *
     * @param database the database, used for transactions
     * @param taskRunner runs the queries off the main thread
     */
    public RoomVolumeRepository(AppDatabase database, TaskRunner taskRunner) {
        this.database = database;
        this.volumeDao = database.volumeDao();
        this.taskRunner = taskRunner;
    }

    @Override
    public void findById(long volumeId, ResultCallback<Optional<Volume>> callback) {
        taskRunner.run(() -> Optional.ofNullable(volumeDao.findById(volumeId))
                .map(EntityMapper::toDomain), callback);
    }

    @Override
    public void save(Volume volume, ResultCallback<Long> callback) {
        taskRunner.run(() -> saveNow(volume), callback);
    }

    @Override
    public void saveWithNewSeries(Series series, Volume volume, ResultCallback<Long> callback) {
        taskRunner.run(() -> database.runInTransaction(() -> {
            long seriesId = database.seriesDao().insert(EntityMapper.toEntity(series));
            saveNow(volume.withSeriesId(seriesId));
            return seriesId;
        }), callback);
    }

    @Override
    public void delete(long volumeId, ResultCallback<Integer> callback) {
        taskRunner.run(() -> volumeDao.deleteById(volumeId), callback);
    }

    private long saveNow(Volume volume) {
        try {
            if (volume.getId() == Volume.NO_ID) {
                return volumeDao.insert(EntityMapper.toEntity(volume));
            }
            volumeDao.update(EntityMapper.toEntity(volume));
            return volume.getId();
        } catch (SQLiteConstraintException duplicate) {
            throw new DuplicateVolumeException(volume.getNumber(), duplicate);
        }
    }
}
