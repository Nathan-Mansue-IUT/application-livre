package fr.but.bibliotheque.ui.series;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.data.repository.LibraryRepositories;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.domain.service.SeriesProgressCalculator;
import fr.but.bibliotheque.ui.common.BaseViewModel;
import fr.but.bibliotheque.ui.common.Event;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** State of the series detail screen: progress figures and volume rows. */
public class SeriesDetailViewModel extends BaseViewModel {

    private final LibraryRepositories repositories;
    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();
    private final MutableLiveData<Long> seriesId = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> seriesDeleted = new MutableLiveData<>();
    private final LiveData<Optional<SeriesSummary>> summary;
    private final LiveData<List<VolumeListItem>> items;

    /** @param repositories give access to the series and volumes */
    public SeriesDetailViewModel(LibraryRepositories repositories) {
        this.repositories = repositories;
        summary = Transformations.switchMap(seriesId, id -> Transformations.map(
                repositories.series().observeById(id),
                content -> content.map(calculator::summarize)));
        items = Transformations.map(summary, current -> current
                .map(VolumeListItem::fromSummary)
                .orElse(Collections.emptyList()));
    }

    /** @param id the series to display; calling it again with the same id does nothing */
    public void start(long id) {
        Long current = seriesId.getValue();
        if (current == null || current != id) {
            seriesId.setValue(id);
        }
    }

    /** @return the progress of the series, empty once it has been deleted */
    public LiveData<Optional<SeriesSummary>> getSummary() {
        return summary;
    }

    public LiveData<List<VolumeListItem>> getItems() {
        return items;
    }

    /** @return emits once the series has been deleted, to leave the screen */
    public LiveData<Event<Boolean>> getSeriesDeleted() {
        return seriesDeleted;
    }

    /** @return the number to propose for a new volume */
    public int suggestNextNumber() {
        return currentSummary()
                .map(current -> calculator.findNextNumberToAdd(current.getVolumes()))
                .orElse(Volume.FIRST_NUMBER);
    }

    /**
     * Changes the ownership of a volume; a volume no longer owned is no longer read.
     *
     * @param volume the volume
     * @param owned the new state
     */
    public void setOwned(Volume volume, boolean owned) {
        if (volume.isOwned() != owned) {
            repositories.volumes().save(volume.withOwned(owned), onSuccess(id -> { }));
        }
    }

    /**
     * Changes the reading state of a volume.
     *
     * @param volume the volume
     * @param read the new state
     */
    public void setRead(Volume volume, boolean read) {
        if (volume.isRead() == read) {
            return;
        }
        if (read && !volume.isOwned()) {
            showMessage(R.string.error_read_without_owned);
            return;
        }
        repositories.volumes().save(volume.withRead(read), onSuccess(id -> { }));
    }

    /**
     * Records a missing volume as bought.
     *
     * @param item the missing row
     */
    public void markAsOwned(VolumeListItem item) {
        Optional<Volume> recorded = item.getVolume();
        if (recorded.isPresent()) {
            setOwned(recorded.get(), true);
            return;
        }
        currentSummary().ifPresent(current -> repositories.volumes().save(
                Volume.builder(item.getNumber()).seriesId(current.getSeries().getId()).build(),
                onSuccess(id -> showMessage(R.string.volume_marked_owned, item.getNumber()))));
    }

    /** Deletes the series and all of its volumes. */
    public void deleteSeries() {
        currentSummary().ifPresent(current -> repositories.series().delete(
                current.getSeries().getId(),
                onSuccess(count -> seriesDeleted.setValue(new Event<>(true)))));
    }

    private Optional<SeriesSummary> currentSummary() {
        Optional<SeriesSummary> current = summary.getValue();
        return current == null ? Optional.empty() : current;
    }
}
