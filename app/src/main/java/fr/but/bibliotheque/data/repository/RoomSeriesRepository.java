package fr.but.bibliotheque.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.async.TaskRunner;
import fr.but.bibliotheque.data.local.EntityMapper;
import fr.but.bibliotheque.data.local.dao.SeriesDao;
import fr.but.bibliotheque.data.local.entity.SeriesWithVolumesEntity;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import java.util.List;
import java.util.Optional;

/** {@link SeriesRepository} backed by the Room database. */
public class RoomSeriesRepository implements SeriesRepository {

    private final SeriesDao seriesDao;
    private final TaskRunner taskRunner;

    /**
     * Creates the repository.
     *
     * @param seriesDao the table access
     * @param taskRunner runs the queries off the main thread
     */
    public RoomSeriesRepository(SeriesDao seriesDao, TaskRunner taskRunner) {
        this.seriesDao = seriesDao;
        this.taskRunner = taskRunner;
    }

    @Override
    public LiveData<List<SeriesWithVolumes>> observeAll() {
        return Transformations.map(seriesDao.observeAllWithVolumes(),
                entities -> EntityMapper.toDomainList(entities));
    }

    @Override
    public LiveData<Optional<SeriesWithVolumes>> observeById(long seriesId) {
        return Transformations.map(seriesDao.observeWithVolumes(seriesId),
                entity -> toOptional(entity));
    }

    @Override
    public void findById(long seriesId, ResultCallback<Optional<SeriesWithVolumes>> callback) {
        taskRunner.run(() -> toOptional(seriesDao.findWithVolumes(seriesId)), callback);
    }

    @Override
    public void insert(Series series, ResultCallback<Long> callback) {
        taskRunner.run(() -> seriesDao.insert(EntityMapper.toEntity(series)), callback);
    }

    @Override
    public void update(Series series, ResultCallback<Integer> callback) {
        taskRunner.run(() -> seriesDao.update(EntityMapper.toEntity(series)), callback);
    }

    @Override
    public void delete(long seriesId, ResultCallback<Integer> callback) {
        taskRunner.run(() -> seriesDao.deleteById(seriesId), callback);
    }

    /** Room returns {@code null} when the row does not exist; the domain uses Optional. */
    private static Optional<SeriesWithVolumes> toOptional(SeriesWithVolumesEntity entity) {
        return Optional.ofNullable(entity).map(EntityMapper::toDomain);
    }
}
