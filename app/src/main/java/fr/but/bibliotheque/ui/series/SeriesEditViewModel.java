package fr.but.bibliotheque.ui.series;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import fr.but.bibliotheque.data.repository.SeriesRepository;
import fr.but.bibliotheque.domain.form.SeriesForm;
import fr.but.bibliotheque.domain.form.SeriesFormError;
import fr.but.bibliotheque.domain.form.SeriesFormValidator;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.ui.common.BaseViewModel;
import fr.but.bibliotheque.ui.common.Event;
import java.util.Collections;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/** State of the series form: creation, renaming and total number of volumes (F11, F14). */
public class SeriesEditViewModel extends BaseViewModel {

    private final SeriesRepository seriesRepository;
    private final SeriesFormValidator validator = new SeriesFormValidator();
    private final MutableLiveData<Event<Series>> loadedSeries = new MutableLiveData<>();
    private final MutableLiveData<Set<SeriesFormError>> errors =
            new MutableLiveData<>(Collections.emptySet());
    private final MutableLiveData<Event<Long>> saved = new MutableLiveData<>();

    private boolean started;
    private Optional<SeriesWithVolumes> edited = Optional.empty();

    /** @param seriesRepository stores the series */
    public SeriesEditViewModel(SeriesRepository seriesRepository) {
        this.seriesRepository = seriesRepository;
    }

    /**
     * Loads the series to edit; does nothing for a new series or if already started.
     *
     * @param seriesId the series to edit, {@link Series#NO_ID} to create one
     */
    public void start(long seriesId) {
        if (started) {
            return;
        }
        started = true;
        if (seriesId != Series.NO_ID) {
            seriesRepository.findById(seriesId, onSuccess(this::onSeriesLoaded));
        }
    }

    /** @return emits once the existing values to put in the form */
    public LiveData<Event<Series>> getLoadedSeries() {
        return loadedSeries;
    }

    public LiveData<Set<SeriesFormError>> getErrors() {
        return errors;
    }

    /** @return emits the identifier of the series once saved */
    public LiveData<Event<Long>> getSaved() {
        return saved;
    }

    /** @return {@code true} when editing an existing series */
    public boolean isEditing() {
        return edited.isPresent();
    }

    /**
     * Validates and saves the form.
     *
     * @param form the typed values
     */
    public void save(SeriesForm form) {
        Set<SeriesFormError> found = validator.validate(form, highestRecordedNumber());
        errors.setValue(found);
        Optional<OptionalInt> total = validator.parseTotal(form);
        if (!found.isEmpty() || !total.isPresent()) {
            return;
        }
        Series.Builder builder = edited
                .map(content -> content.getSeries().toBuilder())
                .orElseGet(() -> Series.builder(form.getTitle()));
        Series series = builder.title(form.getTitle()).author(form.getAuthor())
                .type(form.getType()).totalVolumes(total.get()).build();
        if (isEditing()) {
            seriesRepository.update(series,
                    onSuccess(count -> saved.setValue(new Event<>(series.getId()))));
        } else {
            seriesRepository.insert(series, onSuccess(id -> saved.setValue(new Event<>(id))));
        }
    }

    private void onSeriesLoaded(Optional<SeriesWithVolumes> content) {
        edited = content;
        content.ifPresent(found -> loadedSeries.setValue(new Event<>(found.getSeries())));
    }

    private OptionalInt highestRecordedNumber() {
        return edited
                .map(content -> content.getVolumes().stream().mapToInt(Volume::getNumber).max())
                .orElse(OptionalInt.empty());
    }
}
