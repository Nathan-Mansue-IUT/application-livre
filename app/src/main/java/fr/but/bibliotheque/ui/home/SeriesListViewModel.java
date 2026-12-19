package fr.but.bibliotheque.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import fr.but.bibliotheque.data.repository.SeriesRepository;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.search.SeriesFilter;
import fr.but.bibliotheque.domain.search.SeriesSortOrder;
import fr.but.bibliotheque.domain.search.SeriesSorter;
import fr.but.bibliotheque.domain.service.SeriesProgressCalculator;
import fr.but.bibliotheque.ui.common.BaseViewModel;
import java.util.Collections;
import java.util.List;

/** State of the home screen: the series matching the search, filters and sort order. */
public class SeriesListViewModel extends BaseViewModel {

    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();
    private final SeriesSorter sorter = new SeriesSorter();
    private final MediatorLiveData<List<SeriesSummary>> visibleSeries = new MediatorLiveData<>();
    private final MutableLiveData<Boolean> libraryEmpty = new MutableLiveData<>();
    private final MutableLiveData<Boolean> gridLayout = new MutableLiveData<>(false);
    private final MutableLiveData<SeriesFilter> filter = new MutableLiveData<>(SeriesFilter.none());

    private List<SeriesSummary> allSummaries = Collections.emptyList();
    private SeriesFilter currentFilter = SeriesFilter.none();
    private SeriesSortOrder sortOrder = SeriesSortOrder.NAME;

    /** @param seriesRepository gives the library */
    public SeriesListViewModel(SeriesRepository seriesRepository) {
        visibleSeries.addSource(seriesRepository.observeAll(), this::onLibraryChanged);
    }

    /** @return the series to display, filtered and sorted */
    public LiveData<List<SeriesSummary>> getVisibleSeries() {
        return visibleSeries;
    }

    /** @return {@code true} when the library contains no series at all */
    public LiveData<Boolean> isLibraryEmpty() {
        return libraryEmpty;
    }

    public LiveData<Boolean> isGridLayout() {
        return gridLayout;
    }

    public LiveData<SeriesFilter> getFilter() {
        return filter;
    }

    public SeriesFilter getCurrentFilter() {
        return currentFilter;
    }

    public SeriesSortOrder getSortOrder() {
        return sortOrder;
    }

    /** @param query the text typed in the search field */
    public void setQuery(String query) {
        setFilter(currentFilter.withQuery(query));
    }

    /** @param newFilter the criteria chosen in the filter panel */
    public void setFilter(SeriesFilter newFilter) {
        currentFilter = newFilter;
        filter.setValue(newFilter);
        refresh();
    }

    /** Removes the type, status and reading filters, keeping the search text. */
    public void clearFilters() {
        setFilter(SeriesFilter.none().withQuery(currentFilter.getQuery()));
    }

    /** @param newOrder the sort order chosen in the menu */
    public void setSortOrder(SeriesSortOrder newOrder) {
        sortOrder = newOrder;
        refresh();
    }

    /** Switches between the list and the grid display. */
    public void toggleLayout() {
        gridLayout.setValue(!Boolean.TRUE.equals(gridLayout.getValue()));
    }

    private void onLibraryChanged(List<SeriesWithVolumes> library) {
        allSummaries = calculator.summarizeAll(library);
        libraryEmpty.setValue(allSummaries.isEmpty());
        refresh();
    }

    private void refresh() {
        visibleSeries.setValue(sorter.sort(currentFilter.apply(allSummaries), sortOrder));
    }
}
