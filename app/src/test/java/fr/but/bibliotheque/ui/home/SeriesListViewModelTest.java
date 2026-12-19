package fr.but.bibliotheque.ui.home;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;
import fr.but.bibliotheque.data.repository.SeriesRepository;
import fr.but.bibliotheque.domain.TestData;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.search.SeriesSortOrder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class SeriesListViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final MutableLiveData<List<SeriesWithVolumes>> library = new MutableLiveData<>();
    private SeriesListViewModel viewModel;

    @Before
    public void setUp() {
        SeriesRepository repository = mock(SeriesRepository.class);
        when(repository.observeAll()).thenReturn(library);
        viewModel = new SeriesListViewModel(repository);
        viewModel.getVisibleSeries().observeForever(series -> { });
    }

    private static SeriesWithVolumes content(String title, BookType type, int... owned) {
        Series series = Series.builder(title).type(type).createdAt(TestData.CREATED_AT).build();
        return TestData.content(series, TestData.ownedVolumes(owned));
    }

    private List<String> visibleTitles() {
        return viewModel.getVisibleSeries().getValue().stream()
                .map(summary -> summary.getSeries().getTitle())
                .collect(Collectors.toList());
    }

    @Test
    public void library_isSortedByNameByDefault() {
        library.setValue(Arrays.asList(content("Naruto", BookType.MANGA, 1),
                content("Dune", BookType.NOVEL, 1)));

        assertEquals(Arrays.asList("Dune", "Naruto"), visibleTitles());
        assertFalse(viewModel.isLibraryEmpty().getValue());
    }

    @Test
    public void setQuery_keepsMatchingSeries() {
        library.setValue(Arrays.asList(content("Naruto", BookType.MANGA, 1),
                content("Dune", BookType.NOVEL, 1)));

        viewModel.setQuery("naru");

        assertEquals(Collections.singletonList("Naruto"), visibleTitles());
    }

    @Test
    public void setFilter_byType_keepsMatchingSeries() {
        library.setValue(Arrays.asList(content("Naruto", BookType.MANGA, 1),
                content("Dune", BookType.NOVEL, 1)));

        viewModel.setFilter(viewModel.getCurrentFilter().withType(Optional.of(BookType.NOVEL)));

        assertEquals(Collections.singletonList("Dune"), visibleTitles());
    }

    @Test
    public void clearFilters_keepsQuery() {
        viewModel.setQuery("du");
        viewModel.setFilter(viewModel.getCurrentFilter().withType(Optional.of(BookType.MANGA)));

        viewModel.clearFilters();

        assertEquals("du", viewModel.getCurrentFilter().getQuery());
        assertFalse(viewModel.getCurrentFilter().hasActiveFilters());
    }

    @Test
    public void setSortOrder_byProgress_reordersSeries() {
        Series full = Series.builder("Zelda").totalVolumes(OptionalInt.of(1)).build();
        library.setValue(Arrays.asList(content("Akira", BookType.MANGA, 1),
                TestData.content(full, TestData.ownedVolumes(1))));

        viewModel.setSortOrder(SeriesSortOrder.PROGRESS);

        List<SeriesSummary> visible = viewModel.getVisibleSeries().getValue();
        assertEquals("Zelda", visible.get(0).getSeries().getTitle());
    }

    @Test
    public void emptyLibrary_isReported() {
        library.setValue(Collections.emptyList());

        assertTrue(viewModel.isLibraryEmpty().getValue());
    }

    @Test
    public void toggleLayout_switchesBetweenListAndGrid() {
        assertFalse(viewModel.isGridLayout().getValue());

        viewModel.toggleLayout();

        assertTrue(viewModel.isGridLayout().getValue());
    }
}
