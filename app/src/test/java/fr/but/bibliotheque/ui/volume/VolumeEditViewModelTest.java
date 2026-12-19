package fr.but.bibliotheque.ui.volume;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.image.CoverImageStore;
import fr.but.bibliotheque.data.remote.BookMetadataProvider;
import fr.but.bibliotheque.data.remote.MetadataUnavailableException;
import fr.but.bibliotheque.data.repository.LibraryRepositories;
import fr.but.bibliotheque.data.repository.SeriesRepository;
import fr.but.bibliotheque.data.repository.VolumeRepository;
import fr.but.bibliotheque.domain.TestData;
import fr.but.bibliotheque.domain.form.VolumeForm;
import fr.but.bibliotheque.domain.form.VolumeFormError;
import fr.but.bibliotheque.domain.model.BookMetadata;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class VolumeEditViewModelTest {

    private static final String ISBN = "9782723488525";

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final MutableLiveData<List<SeriesWithVolumes>> library = new MutableLiveData<>();
    private final SeriesRepository seriesRepository = mock(SeriesRepository.class);
    private final VolumeRepository volumeRepository = mock(VolumeRepository.class);
    private final BookMetadataProvider metadataProvider = mock(BookMetadataProvider.class);
    private VolumeEditViewModel viewModel;

    @Before
    public void setUp() {
        when(seriesRepository.observeAll()).thenReturn(library);
        viewModel = new VolumeEditViewModel(
                new LibraryRepositories(seriesRepository, volumeRepository),
                metadataProvider, mock(CoverImageStore.class));
        viewModel.getAvailableSeries().observeForever(series -> { });
        library.setValue(Collections.singletonList(TestData.content(
                TestData.series("Naruto"), TestData.ownedVolumes(1))));
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<ResultCallback<Optional<BookMetadata>>> metadataCallback() {
        return ArgumentCaptor.forClass(ResultCallback.class);
    }

    @Test
    public void save_withInvalidForm_showsErrorsAndSavesNothing() {
        viewModel.save(VolumeForm.builder().numberText("abc").build());

        assertTrue(viewModel.getErrors().getValue().contains(VolumeFormError.MISSING_TITLE));
        assertTrue(viewModel.getErrors().getValue().contains(VolumeFormError.INVALID_NUMBER));
        verify(volumeRepository, never()).save(any(), any());
        verify(volumeRepository, never()).saveWithNewSeries(any(), any(), any());
    }

    @Test
    public void save_withTitleOfExistingSeries_proposesToAttach() {
        // Given a series "Naruto" already in the library (id 1)
        VolumeForm form = VolumeForm.builder().seriesTitle("  NARUTO ").numberText("2").build();

        // When
        viewModel.save(form);

        // Then the user is asked before anything is saved
        assertEquals(1L, viewModel.getAttachProposal().getValue().peek().getId());
        verify(volumeRepository, never()).save(any(), any());

        // When the user accepts, the volume is saved in that series
        viewModel.confirmAttach(viewModel.getAttachProposal().getValue().peek());
        ArgumentCaptor<Volume> saved = ArgumentCaptor.forClass(Volume.class);
        verify(volumeRepository).save(saved.capture(), any());
        assertEquals(1L, saved.getValue().getSeriesId());
        assertEquals(2, saved.getValue().getNumber());
    }

    @Test
    public void declineAttach_createsDistinctSeries() {
        viewModel.save(VolumeForm.builder().seriesTitle("Naruto").numberText("2").build());

        viewModel.declineAttach();

        verify(volumeRepository).saveWithNewSeries(any(), any(), any());
    }

    @Test
    public void save_withSelectedSeries_savesWithoutAsking() {
        viewModel.selectSeries(TestData.series("Naruto"));

        viewModel.save(VolumeForm.builder().seriesTitle("Naruto").numberText("2").build());

        assertNull(viewModel.getAttachProposal().getValue());
        verify(volumeRepository).save(any(), any());
    }

    @Test
    public void save_withoutSeries_createsSingleVolumeSeries() {
        // Given a standalone novel
        VolumeForm form = VolumeForm.builder().volumeTitle("Dune").author("Frank Herbert")
                .type(BookType.NOVEL).build();

        // When
        viewModel.save(form);

        // Then a one-volume series named after the book is created
        ArgumentCaptor<Series> series = ArgumentCaptor.forClass(Series.class);
        verify(volumeRepository).saveWithNewSeries(series.capture(), any(), any());
        assertEquals("Dune", series.getValue().getTitle());
        assertEquals(OptionalInt.of(1), series.getValue().getTotalVolumes());
        assertEquals(BookType.NOVEL, series.getValue().getType());
    }

    @Test
    public void lookUpIsbn_withInvalidIsbn_doesNotCallCatalogue() {
        viewModel.lookUpIsbn("123");

        verify(metadataProvider, never()).findByIsbn(any(), any());
        assertEquals(R.string.error_isbn_invalid,
                viewModel.getMessage().getValue().peek().getTextId());
    }

    @Test
    public void lookUpIsbn_withResult_prefillsForm() {
        ArgumentCaptor<ResultCallback<Optional<BookMetadata>>> callback = metadataCallback();
        viewModel.lookUpIsbn("978-2-7234-8852-5");
        verify(metadataProvider).findByIsbn(eq(ISBN), callback.capture());
        assertTrue(viewModel.isLookingUp().getValue());

        callback.getValue().onSuccess(Optional.of(BookMetadata.builder(ISBN, "Naruto - Tome 5")
                .seriesTitle("Naruto").volumeNumber(OptionalInt.of(5))
                .coverUrl("https://cover").build()));

        VolumePrefill prefill = viewModel.getPrefill().getValue().peek();
        assertEquals("Naruto", prefill.getSeriesTitle().get());
        assertEquals(5, (int) prefill.getNumber().get());
        assertEquals("https://cover", viewModel.getCoverUrl().getValue().get());
        assertFalse(viewModel.isLookingUp().getValue());
    }

    @Test
    public void lookUpIsbn_withoutNetwork_asksForManualInput() {
        ArgumentCaptor<ResultCallback<Optional<BookMetadata>>> callback = metadataCallback();
        viewModel.lookUpIsbn(ISBN);
        verify(metadataProvider).findByIsbn(eq(ISBN), callback.capture());

        callback.getValue().onError(new MetadataUnavailableException(
                MetadataUnavailableException.Reason.NO_NETWORK, "offline", null));

        assertFalse(viewModel.isLookingUp().getValue());
        assertEquals(R.string.error_lookup_offline,
                viewModel.getMessage().getValue().peek().getTextId());
    }

    @Test
    public void lookUpIsbn_withQuotaExceeded_saysServiceIsUnavailable() {
        ArgumentCaptor<ResultCallback<Optional<BookMetadata>>> callback = metadataCallback();
        viewModel.lookUpIsbn(ISBN);
        verify(metadataProvider).findByIsbn(eq(ISBN), callback.capture());

        callback.getValue().onError(new MetadataUnavailableException(
                MetadataUnavailableException.Reason.SERVICE_UNAVAILABLE, "429", null));

        assertEquals(R.string.error_lookup_unavailable,
                viewModel.getMessage().getValue().peek().getTextId());
    }
}
