package fr.but.bibliotheque.data.repository;

import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.Optional;

/**
 * Stores the volumes of the library. Saving a volume whose number already exists in its series
 * fails with a {@link fr.but.bibliotheque.domain.exception.DuplicateVolumeException}.
 */
public interface VolumeRepository {

    /**
     * Loads one volume.
     *
     * @param volumeId the identifier of the volume
     * @param callback receives the volume, empty if it does not exist
     */
    void findById(long volumeId, ResultCallback<Optional<Volume>> callback);

    /**
     * Creates the volume if it has no identifier, updates it otherwise.
     *
     * @param volume the volume to save
     * @param callback receives the identifier of the volume
     */
    void save(Volume volume, ResultCallback<Long> callback);

    /**
     * Creates a series and its first volume in one transaction.
     *
     * @param series the new series, without identifier
     * @param volume the volume to add (its series identifier is ignored)
     * @param callback receives the identifier of the new series
     */
    void saveWithNewSeries(Series series, Volume volume, ResultCallback<Long> callback);

    /**
     * Deletes a volume.
     *
     * @param volumeId the identifier of the volume
     * @param callback receives the number of deleted volumes
     */
    void delete(long volumeId, ResultCallback<Integer> callback);
}
