package fr.but.bibliotheque.ui.volume;

import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.image.CoverImageStore;
import fr.but.bibliotheque.data.remote.BookMetadataProvider;
import fr.but.bibliotheque.data.remote.MetadataUnavailableException;
import fr.but.bibliotheque.data.repository.LibraryRepositories;
import fr.but.bibliotheque.domain.form.VolumeForm;
import fr.but.bibliotheque.domain.form.VolumeFormError;
import fr.but.bibliotheque.domain.form.VolumeFormValidator;
import fr.but.bibliotheque.domain.isbn.IsbnValidator;
import fr.but.bibliotheque.domain.model.BookMetadata;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.domain.service.SeriesMatcher;
import fr.but.bibliotheque.domain.service.SeriesProgressCalculator;
import fr.but.bibliotheque.domain.util.Texts;
import fr.but.bibliotheque.ui.common.BaseViewModel;
import fr.but.bibliotheque.ui.common.Event;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * State of the volume form: manual input, ISBN lookup (F04, F05), cover (F06), attachment to an
 * existing series (F13) and move to another series (F12).
 */
public class VolumeEditViewModel extends BaseViewModel {

    private final LibraryRepositories repositories;
    private final BookMetadataProvider metadataProvider;
    private final CoverImageStore coverStore;
    private final IsbnValidator isbnValidator = new IsbnValidator();
    private final VolumeFormValidator validator = new VolumeFormValidator(isbnValidator);
    private final SeriesMatcher seriesMatcher = new SeriesMatcher();
    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();

    private final MediatorLiveData<List<Series>> availableSeries = new MediatorLiveData<>();
    private final MutableLiveData<Event<VolumePrefill>> prefill = new MutableLiveData<>();
    private final MutableLiveData<Optional<String>> coverUrl =
            new MutableLiveData<>(Optional.empty());
    private final MutableLiveData<Boolean> lookingUp = new MutableLiveData<>(false);
    private final MutableLiveData<Set<VolumeFormError>> errors =
            new MutableLiveData<>(Collections.emptySet());
    private final MutableLiveData<Event<Series>> attachProposal = new MutableLiveData<>();
    private final MutableLiveData<Event<Long>> saved = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> deleted = new MutableLiveData<>();

    private boolean started;
    private Optional<Volume> editedVolume = Optional.empty();
    private Optional<Series> selectedSeries = Optional.empty();
    private Optional<VolumeForm> pendingForm = Optional.empty();

    /**
     * Creates the ViewModel.
     *
     * @param repositories store the series and volumes
     * @param metadataProvider looks up books by ISBN
     * @param coverStore keeps the pictures chosen in the gallery
     */
    public VolumeEditViewModel(LibraryRepositories repositories,
            BookMetadataProvider metadataProvider, CoverImageStore coverStore) {
        this.repositories = repositories;
        this.metadataProvider = metadataProvider;
        this.coverStore = coverStore;
        availableSeries.addSource(repositories.series().observeAll(),
                library -> availableSeries.setValue(library.stream()
                        .map(SeriesWithVolumes::getSeries)
                        .collect(Collectors.toList())));
    }

    /**
     * Initialises the form once, from the navigation arguments.
     *
     * @param args the volume to edit, or the series, number or ISBN of a new volume
     */
    public void start(VolumeEditArgs args) {
        if (started) {
            return;
        }
        started = true;
        if (args.getVolumeId() != Volume.NO_ID) {
            repositories.volumes().findById(args.getVolumeId(), onSuccess(this::onVolumeLoaded));
        } else if (args.getSeriesId() != Series.NO_ID) {
            repositories.series().findById(args.getSeriesId(),
                    onSuccess(content -> onSeriesLoaded(content, args.getNumber())));
        }
        args.getIsbn().ifPresent(this::lookUpIsbn);
    }

    /** @return the existing series, proposed while typing the series title */
    public LiveData<List<Series>> getAvailableSeries() {
        return availableSeries;
    }

    /** @return values to write once into the form */
    public LiveData<Event<VolumePrefill>> getPrefill() {
        return prefill;
    }

    public LiveData<Optional<String>> getCoverUrl() {
        return coverUrl;
    }

    /** @return {@code true} while the ISBN lookup is running */
    public LiveData<Boolean> isLookingUp() {
        return lookingUp;
    }

    public LiveData<Set<VolumeFormError>> getErrors() {
        return errors;
    }

    /** @return emits a series with the same title, to propose attaching the volume to it */
    public LiveData<Event<Series>> getAttachProposal() {
        return attachProposal;
    }

    /** @return emits the series of the saved volume */
    public LiveData<Event<Long>> getSaved() {
        return saved;
    }

    public LiveData<Event<Boolean>> getDeleted() {
        return deleted;
    }

    /** @return {@code true} when editing an existing volume */
    public boolean isEditing() {
        return editedVolume.isPresent();
    }

    /**
     * Remembers the series picked in the suggestions and fills its author and type.
     *
     * @param series the chosen series
     */
    public void selectSeries(Series series) {
        selectedSeries = Optional.of(series);
        prefill.setValue(new Event<>(new VolumePrefill()
                .author(series.getAuthor())
                .type(series.getType())));
    }

    /**
     * Looks up the book in the catalogue and fills the form with its information.
     *
     * @param rawIsbn the ISBN typed or scanned
     */
    public void lookUpIsbn(String rawIsbn) {
        Optional<String> isbn = isbnValidator.normalize(rawIsbn);
        if (!isbn.isPresent()) {
            showMessage(R.string.error_isbn_invalid);
            return;
        }
        prefill.setValue(new Event<>(new VolumePrefill().isbn(isbn.get())));
        lookingUp.setValue(true);
        metadataProvider.findByIsbn(isbn.get(), new ResultCallback<Optional<BookMetadata>>() {
            @Override
            public void onSuccess(Optional<BookMetadata> metadata) {
                lookingUp.setValue(false);
                onMetadataFound(metadata);
            }

            @Override
            public void onError(Exception error) {
                lookingUp.setValue(false);
                showMessage(isOffline(error) ? R.string.error_lookup_offline
                        : R.string.error_lookup_unavailable);
            }
        });
    }

    /** @param picture the picture chosen in the gallery */
    public void onCoverPicked(Uri picture) {
        coverStore.importImage(picture, onSuccess(path -> coverUrl.setValue(Optional.of(path))));
    }

    /** Removes the cover of the volume. */
    public void removeCover() {
        coverUrl.setValue(Optional.empty());
    }

    /**
     * Validates and saves the form, possibly after proposing to attach the volume to an
     * existing series with the same title.
     *
     * @param form the typed values
     */
    public void save(VolumeForm form) {
        Set<VolumeFormError> found = validator.validate(form);
        errors.setValue(found);
        if (!found.isEmpty()) {
            return;
        }
        String seriesTitle = form.resolveSeriesTitle();
        Optional<Series> chosen = selectedSeries.filter(series ->
                Texts.caseInsensitiveKey(series.getTitle())
                        .equals(Texts.caseInsensitiveKey(seriesTitle)));
        if (chosen.isPresent()) {
            saveInSeries(form, chosen.get());
            return;
        }
        Optional<Series> sameTitle = seriesMatcher.findByTitle(currentSeries(), seriesTitle);
        if (!sameTitle.isPresent()) {
            saveInNewSeries(form);
        } else if (isCurrentSeries(sameTitle.get())) {
            saveInSeries(form, sameTitle.get());
        } else {
            pendingForm = Optional.of(form);
            attachProposal.setValue(new Event<>(sameTitle.get()));
        }
    }

    /**
     * The user accepted to attach the volume to the proposed series.
     *
     * @param series the proposed series
     */
    public void confirmAttach(Series series) {
        pendingForm.ifPresent(form -> saveInSeries(form, series));
        pendingForm = Optional.empty();
    }

    /** The user prefers to create a distinct series with the same title. */
    public void declineAttach() {
        pendingForm.ifPresent(this::saveInNewSeries);
        pendingForm = Optional.empty();
    }

    /** Deletes the edited volume. */
    public void delete() {
        editedVolume.ifPresent(volume -> repositories.volumes().delete(volume.getId(),
                onSuccess(count -> deleted.setValue(new Event<>(true)))));
    }

    private void onVolumeLoaded(Optional<Volume> volume) {
        if (!volume.isPresent()) {
            showMessage(R.string.error_volume_not_found);
            return;
        }
        editedVolume = volume;
        coverUrl.setValue(volume.get().getCoverUrl());
        repositories.series().findById(volume.get().getSeriesId(),
                onSuccess(content -> content.ifPresent(found -> prefillEdition(found,
                        volume.get()))));
    }

    private void prefillEdition(SeriesWithVolumes content, Volume volume) {
        Series series = content.getSeries();
        selectedSeries = Optional.of(series);
        prefill.setValue(new Event<>(new VolumePrefill()
                .seriesTitle(series.getTitle())
                .author(series.getAuthor())
                .type(series.getType())
                .number(volume.getNumber())
                .volumeTitle(volume.getTitle().orElse(""))
                .isbn(volume.getIsbn().orElse(""))
                .owned(volume.isOwned())
                .read(volume.isRead())));
    }

    private void onSeriesLoaded(Optional<SeriesWithVolumes> content, Optional<Integer> number) {
        content.ifPresent(found -> {
            Series series = found.getSeries();
            selectedSeries = Optional.of(series);
            prefill.setValue(new Event<>(new VolumePrefill()
                    .seriesTitle(series.getTitle())
                    .author(series.getAuthor())
                    .type(series.getType())
                    .number(number.orElseGet(() ->
                            calculator.findNextNumberToAdd(found.getVolumes())))));
        });
    }

    private void onMetadataFound(Optional<BookMetadata> metadata) {
        if (!metadata.isPresent()) {
            showMessage(R.string.isbn_not_found);
            return;
        }
        BookMetadata book = metadata.get();
        VolumePrefill values = new VolumePrefill().volumeTitle(book.getTitle());
        book.getSeriesTitle().ifPresent(values::seriesTitle);
        book.getVolumeNumber().ifPresent(values::number);
        if (!book.getAuthor().isEmpty()) {
            values.author(book.getAuthor());
        }
        prefill.setValue(new Event<>(values));
        Optional<String> currentCover = coverUrl.getValue();
        if (currentCover == null || !currentCover.isPresent()) {
            coverUrl.setValue(book.getCoverUrl());
        }
        showMessage(R.string.isbn_found);
    }

    private static boolean isOffline(Exception error) {
        return error instanceof MetadataUnavailableException
                && ((MetadataUnavailableException) error).getReason()
                        == MetadataUnavailableException.Reason.NO_NETWORK;
    }

    private boolean isCurrentSeries(Series series) {
        return editedVolume.map(volume -> volume.getSeriesId() == series.getId()).orElse(false);
    }

    private List<Series> currentSeries() {
        List<Series> series = availableSeries.getValue();
        return series == null ? Collections.emptyList() : series;
    }

    private void saveInSeries(VolumeForm form, Series series) {
        Volume volume = buildVolume(form).withSeriesId(series.getId());
        repositories.volumes().save(volume,
                onSuccess(id -> saved.setValue(new Event<>(series.getId()))));
    }

    /** A volume without series becomes a single-volume series (F10). */
    private void saveInNewSeries(VolumeForm form) {
        Volume volume = buildVolume(form);
        boolean singleVolume = form.isStandalone() && volume.getNumber() == Volume.FIRST_NUMBER;
        Series series = Series.builder(form.resolveSeriesTitle())
                .author(form.getAuthor())
                .type(form.getType())
                .totalVolumes(singleVolume ? OptionalInt.of(1) : OptionalInt.empty())
                .coverUrl(volume.getCoverUrl().orElse(null))
                .build();
        repositories.volumes().saveWithNewSeries(series, volume,
                onSuccess(seriesId -> saved.setValue(new Event<>(seriesId))));
    }

    private Volume buildVolume(VolumeForm form) {
        int number = validator.parseNumber(form).orElse(Volume.FIRST_NUMBER);
        Volume.Builder builder = editedVolume
                .map(Volume::toBuilder)
                .orElseGet(() -> Volume.builder(number));
        Optional<String> cover = coverUrl.getValue();
        return builder.number(number)
                .title(form.getVolumeTitle())
                .isbn(validator.parseIsbn(form).orElse(null))
                .coverUrl(cover == null ? null : cover.orElse(null))
                .owned(form.isOwned())
                .read(form.isOwned() && form.isRead())
                .build();
    }
}
