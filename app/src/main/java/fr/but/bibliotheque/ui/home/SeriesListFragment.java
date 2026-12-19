package fr.but.bibliotheque.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.FragmentSeriesListBinding;
import fr.but.bibliotheque.di.ViewModelFactory;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.search.SeriesSortOrder;
import fr.but.bibliotheque.ui.common.Messages;
import fr.but.bibliotheque.ui.scan.ScannerFragment;
import fr.but.bibliotheque.ui.series.SeriesDetailFragment;
import fr.but.bibliotheque.ui.series.SeriesEditFragment;
import fr.but.bibliotheque.ui.volume.VolumeEditArgs;
import java.util.List;

/** Home screen: the series of the library with search, filters, sort and add button. */
public class SeriesListFragment extends Fragment implements MenuProvider {

    private static final int ADD_CHOICE_SCAN = 0;
    private static final int ADD_CHOICE_VOLUME = 1;

    private FragmentSeriesListBinding binding;
    private SeriesListViewModel viewModel;
    private SeriesAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSeriesListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this))
                .get(SeriesListViewModel.class);
        adapter = new SeriesAdapter(new SeriesSummaryFormatter(requireContext()),
                this::openSeries);
        binding.seriesList.setAdapter(adapter);
        binding.addButton.setOnClickListener(button -> showAddChoices());
        binding.emptyAddButton.setOnClickListener(button -> showAddChoices());

        viewModel.getVisibleSeries().observe(getViewLifecycleOwner(), this::showSeries);
        viewModel.isLibraryEmpty().observe(getViewLifecycleOwner(), empty -> updateEmptyState());
        viewModel.isGridLayout().observe(getViewLifecycleOwner(), this::applyLayout);
        viewModel.getFilter().observe(getViewLifecycleOwner(),
                filter -> requireActivity().invalidateMenu());
        Messages.observe(this, viewModel.getMessage());
        observeScanResult();
        requireActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_series_list, menu);
        SearchView searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();
        if (searchView != null) {
            setUpSearch(searchView);
        }
    }

    @Override
    public void onPrepareMenu(@NonNull Menu menu) {
        menu.findItem(sortMenuId(viewModel.getSortOrder())).setChecked(true);
        menu.findItem(R.id.action_filter).setTitle(viewModel.getCurrentFilter().hasActiveFilters()
                ? R.string.action_filter_active : R.string.action_filter);
        boolean grid = Boolean.TRUE.equals(viewModel.isGridLayout().getValue());
        MenuItem layoutItem = menu.findItem(R.id.action_toggle_layout);
        layoutItem.setIcon(grid ? R.drawable.ic_view_list : R.drawable.ic_view_grid);
        layoutItem.setTitle(grid ? R.string.action_show_list : R.string.action_show_grid);
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter) {
            new FilterBottomSheet().show(getChildFragmentManager(), FilterBottomSheet.TAG);
        } else if (id == R.id.action_toggle_layout) {
            viewModel.toggleLayout();
        } else if (id == R.id.sort_name) {
            changeSortOrder(SeriesSortOrder.NAME);
        } else if (id == R.id.sort_created_at) {
            changeSortOrder(SeriesSortOrder.CREATED_AT);
        } else if (id == R.id.sort_progress) {
            changeSortOrder(SeriesSortOrder.PROGRESS);
        } else {
            return false;
        }
        return true;
    }

    private void setUpSearch(SearchView searchView) {
        searchView.setQueryHint(getString(R.string.search_hint));
        String query = viewModel.getCurrentFilter().getQuery();
        if (!query.isEmpty()) {
            searchView.setIconified(false);
            searchView.setQuery(query, false);
        }
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                viewModel.setQuery(text);
                return true;
            }
        });
    }

    private void changeSortOrder(SeriesSortOrder order) {
        viewModel.setSortOrder(order);
        requireActivity().invalidateMenu();
    }

    private static int sortMenuId(SeriesSortOrder order) {
        switch (order) {
            case CREATED_AT:
                return R.id.sort_created_at;
            case PROGRESS:
                return R.id.sort_progress;
            case NAME:
            default:
                return R.id.sort_name;
        }
    }

    private void showSeries(List<SeriesSummary> series) {
        adapter.submitList(series);
        updateEmptyState();
    }

    private void updateEmptyState() {
        boolean libraryEmpty = Boolean.TRUE.equals(viewModel.isLibraryEmpty().getValue());
        List<SeriesSummary> visible = viewModel.getVisibleSeries().getValue();
        boolean noResult = !libraryEmpty && visible != null && visible.isEmpty();
        binding.emptyLibrary.setVisibility(libraryEmpty ? View.VISIBLE : View.GONE);
        binding.noResult.setVisibility(noResult ? View.VISIBLE : View.GONE);
        binding.seriesList.setVisibility(libraryEmpty || noResult ? View.GONE : View.VISIBLE);
    }

    private void applyLayout(boolean grid) {
        binding.seriesList.setAdapter(null);
        adapter.setGridLayout(grid);
        binding.seriesList.setLayoutManager(grid
                ? new GridLayoutManager(requireContext(),
                        getResources().getInteger(R.integer.series_grid_columns))
                : new LinearLayoutManager(requireContext()));
        binding.seriesList.setAdapter(adapter);
        requireActivity().invalidateMenu();
    }

    private void showAddChoices() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_choice_title)
                .setItems(R.array.add_choices, (dialog, which) -> onAddChoice(which))
                .show();
    }

    private void onAddChoice(int choice) {
        NavController navController = NavHostFragment.findNavController(this);
        if (choice == ADD_CHOICE_SCAN) {
            navController.navigate(R.id.scannerFragment);
        } else if (choice == ADD_CHOICE_VOLUME) {
            navController.navigate(R.id.volumeEditFragment, VolumeEditArgs.forNewVolume());
        } else {
            navController.navigate(R.id.seriesEditFragment, SeriesEditFragment.argsForNew());
        }
    }

    /** The scanner, opened from this screen, sends back the ISBN it read. */
    private void observeScanResult() {
        NavBackStackEntry entry =
                NavHostFragment.findNavController(this).getCurrentBackStackEntry();
        if (entry == null) {
            return;
        }
        entry.getSavedStateHandle().<String>getLiveData(ScannerFragment.RESULT_ISBN)
                .observe(getViewLifecycleOwner(), isbn -> {
                    if (isbn != null) {
                        entry.getSavedStateHandle().remove(ScannerFragment.RESULT_ISBN);
                        NavHostFragment.findNavController(this).navigate(
                                R.id.volumeEditFragment, VolumeEditArgs.forIsbn(isbn));
                    }
                });
    }

    private void openSeries(SeriesSummary summary) {
        NavHostFragment.findNavController(this).navigate(R.id.seriesDetailFragment,
                SeriesDetailFragment.args(summary.getSeries().getId()));
    }
}
