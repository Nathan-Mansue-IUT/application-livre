package fr.but.bibliotheque.ui.series;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.FragmentSeriesDetailBinding;
import fr.but.bibliotheque.di.ViewModelFactory;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.ui.common.CoverLoader;
import fr.but.bibliotheque.ui.common.Messages;
import fr.but.bibliotheque.ui.home.SeriesSummaryFormatter;
import fr.but.bibliotheque.ui.volume.VolumeEditArgs;
import java.util.Optional;
import java.util.OptionalInt;

/** Detail of a series: progress, missing volumes and list of volumes (F21 to F24, F31). */
public class SeriesDetailFragment extends Fragment implements MenuProvider,
        VolumeAdapter.Listener {

    /** Argument holding the identifier of the series. */
    public static final String ARG_SERIES_ID = "seriesId";

    private FragmentSeriesDetailBinding binding;
    private SeriesDetailViewModel viewModel;
    private SeriesSummaryFormatter formatter;
    private VolumeAdapter adapter;

    /**
     * Builds the navigation arguments.
     *
     * @param seriesId the series to display
     * @return the arguments
     */
    public static Bundle args(long seriesId) {
        Bundle args = new Bundle();
        args.putLong(ARG_SERIES_ID, seriesId);
        return args;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSeriesDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        formatter = new SeriesSummaryFormatter(requireContext());
        adapter = new VolumeAdapter(this);
        binding.volumeList.setAdapter(adapter);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this))
                .get(SeriesDetailViewModel.class);
        viewModel.start(requireArguments().getLong(ARG_SERIES_ID, Series.NO_ID));

        viewModel.getSummary().observe(getViewLifecycleOwner(), this::showSummary);
        viewModel.getItems().observe(getViewLifecycleOwner(), adapter::submitList);
        viewModel.getSeriesDeleted().observe(getViewLifecycleOwner(), event -> event.consume()
                .ifPresent(deleted -> NavHostFragment.findNavController(this).navigateUp()));
        Messages.observe(this, viewModel.getMessage());
        binding.addVolumeButton.setOnClickListener(button ->
                openVolumeForm(VolumeEditArgs.forSeries(seriesId(),
                        viewModel.suggestNextNumber())));
        requireActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_series_detail, menu);
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_edit_series) {
            NavHostFragment.findNavController(this).navigate(R.id.seriesEditFragment,
                    SeriesEditFragment.argsForEdit(seriesId()));
            return true;
        }
        if (item.getItemId() == R.id.action_delete_series) {
            confirmDeletion();
            return true;
        }
        return false;
    }

    @Override
    public void onItemClicked(VolumeListItem item) {
        Optional<Volume> volume = item.getVolume();
        openVolumeForm(volume.isPresent()
                ? VolumeEditArgs.forVolume(volume.get().getId())
                : VolumeEditArgs.forSeries(seriesId(), item.getNumber()));
    }

    @Override
    public void onMarkOwned(VolumeListItem item) {
        viewModel.markAsOwned(item);
    }

    @Override
    public void onOwnedChanged(Volume volume, boolean owned) {
        viewModel.setOwned(volume, owned);
    }

    @Override
    public void onReadChanged(Volume volume, boolean read) {
        viewModel.setRead(volume, read);
    }

    private long seriesId() {
        return requireArguments().getLong(ARG_SERIES_ID, Series.NO_ID);
    }

    private void openVolumeForm(Bundle args) {
        NavHostFragment.findNavController(this).navigate(R.id.volumeEditFragment, args);
    }

    private void showSummary(Optional<SeriesSummary> summary) {
        if (!summary.isPresent()) {
            return;
        }
        SeriesSummary current = summary.get();
        Series series = current.getSeries();
        setScreenTitle(series.getTitle());
        CoverLoader.load(binding.header.cover, current.getContent().findDisplayCover());
        binding.header.title.setText(series.getTitle());
        binding.header.author.setText(series.getAuthor());
        binding.header.author.setVisibility(series.getAuthor().isEmpty() ? View.GONE
                : View.VISIBLE);
        binding.header.typeAndStatus.setText(formatter.typeAndStatusText(current));
        binding.header.owned.setText(formatter.ownedText(current));
        binding.header.read.setText(formatter.readText(current));
        binding.header.position.setText(formatter.positionText(current));
        binding.header.nextToRead.setText(formatter.nextToReadText(current));
        showMissing(formatter.missingText(current));
        showProgress(formatter.progressPercent(current));
        binding.emptyVolumes.setVisibility(current.getVolumes().isEmpty() ? View.VISIBLE
                : View.GONE);
    }

    private void showMissing(String missingText) {
        binding.header.missing.setText(missingText);
        binding.header.missing.setVisibility(missingText.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showProgress(OptionalInt percent) {
        binding.header.progress.setVisibility(percent.isPresent() ? View.VISIBLE : View.GONE);
        binding.header.progress.setProgress(percent.orElse(0));
    }

    private void setScreenTitle(String title) {
        ActionBar actionBar = ((AppCompatActivity) requireActivity()).getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(title);
        }
    }

    private void confirmDeletion() {
        Optional<SeriesSummary> summary = viewModel.getSummary().getValue();
        if (summary == null || !summary.isPresent()) {
            return;
        }
        int volumeCount = summary.get().getVolumes().size();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_series_title)
                .setMessage(getResources().getQuantityString(R.plurals.delete_series_message,
                        volumeCount, summary.get().getSeries().getTitle(), volumeCount))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        viewModel.deleteSeries())
                .show();
    }
}
