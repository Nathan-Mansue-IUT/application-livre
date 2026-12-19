package fr.but.bibliotheque.ui.series;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.repository.SeriesRepository;
import fr.but.bibliotheque.domain.TestData;
import fr.but.bibliotheque.domain.form.SeriesForm;
import fr.but.bibliotheque.domain.form.SeriesFormError;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class SeriesEditViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final SeriesRepository repository = mock(SeriesRepository.class);
    private final SeriesEditViewModel viewModel = new SeriesEditViewModel(repository);

    @SuppressWarnings("unchecked")
    private static <T> ArgumentCaptor<ResultCallback<T>> callbackCaptor() {
        return ArgumentCaptor.forClass(ResultCallback.class);
    }

    @Test
    public void save_withoutTitle_showsErrorAndSavesNothing() {
        viewModel.save(SeriesForm.builder().build());

        assertTrue(viewModel.getErrors().getValue().contains(SeriesFormError.MISSING_TITLE));
        verify(repository, never()).insert(any(), any());
    }

    @Test
    public void save_newSeries_insertsAndReportsIdentifier() {
        ArgumentCaptor<Series> series = ArgumentCaptor.forClass(Series.class);
        ArgumentCaptor<ResultCallback<Long>> callback = callbackCaptor();

        viewModel.save(SeriesForm.builder().title("One Piece").totalText("").build());
        verify(repository).insert(series.capture(), callback.capture());
        callback.getValue().onSuccess(7L);

        assertEquals("One Piece", series.getValue().getTitle());
        assertEquals(OptionalInt.empty(), series.getValue().getTotalVolumes());
        assertEquals(7L, (long) viewModel.getSaved().getValue().peek());
    }

    @Test
    public void save_existingSeries_renamesIt() {
        ArgumentCaptor<ResultCallback<Optional<SeriesWithVolumes>>> loaded = callbackCaptor();
        viewModel.start(1L);
        verify(repository).findById(eq(1L), loaded.capture());
        loaded.getValue().onSuccess(Optional.of(TestData.content(TestData.series("Naruto"),
                TestData.ownedVolumes(1, 2))));

        ArgumentCaptor<Series> series = ArgumentCaptor.forClass(Series.class);
        viewModel.save(SeriesForm.builder().title("Naruto Shippuden").totalText("2").build());

        verify(repository).update(series.capture(), any());
        assertEquals(1L, series.getValue().getId());
        assertEquals("Naruto Shippuden", series.getValue().getTitle());
        assertTrue(viewModel.isEditing());
    }

    @Test
    public void save_withTotalBelowRecordedVolumes_isRefused() {
        ArgumentCaptor<ResultCallback<Optional<SeriesWithVolumes>>> loaded = callbackCaptor();
        viewModel.start(1L);
        verify(repository).findById(eq(1L), loaded.capture());
        loaded.getValue().onSuccess(Optional.of(TestData.content(TestData.series("Naruto"),
                TestData.ownedVolumes(1, 2, 3))));

        viewModel.save(SeriesForm.builder().title("Naruto").totalText("2").build());

        assertTrue(viewModel.getErrors().getValue()
                .contains(SeriesFormError.TOTAL_BELOW_RECORDED_VOLUMES));
        verify(repository, never()).update(any(), any());
    }
}
