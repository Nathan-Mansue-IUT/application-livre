package fr.but.bibliotheque.data.repository;

import androidx.lifecycle.LiveData;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import java.util.List;
import java.util.Optional;

/** Stores the series of the library. */
public interface SeriesRepository {

    /** @return every series with its volumes, updated whenever the library changes */
    LiveData<List<SeriesWithVolumes>> observeAll();

    /**
     * Observes one series.
     *
     * @param seriesId the identifier of the series
     * @return the series with its volumes, empty once it has been deleted
     */
    LiveData<Optional<SeriesWithVolumes>> observeById(long seriesId);

    /**
     * Loads one series once.
     *
     * @param seriesId the identifier of the series
     * @param callback receives the series, empty if it does not exist
     */
    void findById(long seriesId, ResultCallback<Optional<SeriesWithVolumes>> callback);

    /**
     * Creates a series.
     *
     * @param series the series to create, without identifier
     * @param callback receives the identifier of the new series
     */
    void insert(Series series, ResultCallback<Long> callback);

    /**
     * Updates a series (rename, author, total...).
     *
     * @param series the series with its new values
     * @param callback receives the number of updated rows
     */
    void update(Series series, ResultCallback<Integer> callback);

    /**
     * Deletes a series and all of its volumes.
     *
     * @param seriesId the identifier of the series
     * @param callback receives the number of deleted series
     */
    void delete(long seriesId, ResultCallback<Integer> callback);
}
