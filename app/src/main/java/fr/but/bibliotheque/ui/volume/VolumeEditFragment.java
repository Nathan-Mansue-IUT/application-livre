package fr.but.bibliotheque.ui.volume;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.FragmentVolumeEditBinding;
import fr.but.bibliotheque.di.ViewModelFactory;
import fr.but.bibliotheque.domain.form.VolumeForm;
import fr.but.bibliotheque.domain.form.VolumeFormError;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.ui.common.CoverLoader;
import fr.but.bibliotheque.ui.common.Labels;
import fr.but.bibliotheque.ui.common.Messages;
import fr.but.bibliotheque.ui.scan.ScannerFragment;
import fr.but.bibliotheque.ui.series.SeriesDetailFragment;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Form adding or editing a volume, by hand, by ISBN or by scanning its barcode. */
public class VolumeEditFragment extends Fragment implements MenuProvider {

    private FragmentVolumeEditBinding binding;
    private VolumeEditViewModel viewModel;
    private final List<Series> suggestions = new ArrayList<>();

    private final ActivityResultLauncher<PickVisualMediaRequest> pictureLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), picture -> {
                if (picture != null) {
                    viewModel.onCoverPicked(picture);
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentVolumeEditBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this))
                .get(VolumeEditViewModel.class);
        VolumeEditArgs args = VolumeEditArgs.fromBundle(getArguments());
        binding.typeInput.setSimpleItems(Labels.bookTypes(requireContext()));
        if (savedInstanceState == null) {
            showType(BookType.MANGA);
        }
        setUpListeners();
        observeViewModel();
        observeScanResult();
        viewModel.start(args);
        setScreenTitle(args.getVolumeId() == Volume.NO_ID
                ? R.string.title_add_volume : R.string.title_edit_volume);
        requireActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_volume_edit, menu);
    }

    @Override
    public void onPrepareMenu(@NonNull Menu menu) {
        menu.findItem(R.id.action_delete_volume).setVisible(viewModel.isEditing());
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_delete_volume) {
            confirmDeletion();
            return true;
        }
        return false;
    }

    private void setUpListeners() {
        binding.isbnLayout.setEndIconOnClickListener(icon ->
                viewModel.lookUpIsbn(textOf(binding.isbnInput.getText())));
        binding.scanButton.setOnClickListener(button ->
                NavHostFragment.findNavController(this).navigate(R.id.scannerFragment));
        // The position is relative to the filtered suggestions: match the chosen title instead.
        binding.seriesInput.setOnItemClickListener((parent, item, position, id) -> {
            Object title = parent.getItemAtPosition(position);
            for (Series series : suggestions) {
                if (series.getTitle().equals(title)) {
                    viewModel.selectSeries(series);
                    return;
                }
            }
        });
        binding.ownedCheckbox.setOnCheckedChangeListener((button, owned) -> {
            binding.readCheckbox.setEnabled(owned);
            if (!owned) {
                binding.readCheckbox.setChecked(false);
            }
        });
        binding.pickCoverButton.setOnClickListener(button -> pictureLauncher.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        binding.removeCoverButton.setOnClickListener(button -> viewModel.removeCover());
        binding.saveButton.setOnClickListener(button -> viewModel.save(readForm()));
    }

    private void observeViewModel() {
        viewModel.getAvailableSeries().observe(getViewLifecycleOwner(), this::showSuggestions);
        viewModel.getPrefill().observe(getViewLifecycleOwner(),
                event -> event.consume().ifPresent(this::applyPrefill));
        viewModel.getCoverUrl().observe(getViewLifecycleOwner(), this::showCover);
        viewModel.isLookingUp().observe(getViewLifecycleOwner(), running -> {
            binding.lookupProgress.setVisibility(running ? View.VISIBLE : View.GONE);
            binding.isbnLayout.setEnabled(!running);
        });
        viewModel.getErrors().observe(getViewLifecycleOwner(), this::showErrors);
        viewModel.getAttachProposal().observe(getViewLifecycleOwner(),
                event -> event.consume().ifPresent(this::proposeAttach));
        viewModel.getSaved().observe(getViewLifecycleOwner(),
                event -> event.consume().ifPresent(this::onSaved));
        viewModel.getDeleted().observe(getViewLifecycleOwner(), event -> event.consume()
                .ifPresent(done -> NavHostFragment.findNavController(this).navigateUp()));
        Messages.observe(this, viewModel.getMessage());
    }

    /** The scanner sends back the ISBN it read through the saved state of this screen. */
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
                        viewModel.lookUpIsbn(isbn);
                    }
                });
    }

    private void showSuggestions(List<Series> series) {
        suggestions.clear();
        suggestions.addAll(series);
        List<String> titles = new ArrayList<>();
        for (Series item : series) {
            titles.add(item.getTitle());
        }
        binding.seriesInput.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, titles));
    }

    private void applyPrefill(VolumePrefill values) {
        values.getSeriesTitle().ifPresent(text -> binding.seriesInput.setText(text, false));
        values.getVolumeTitle().ifPresent(binding.titleInput::setText);
        values.getNumber().ifPresent(number -> binding.numberInput.setText(
                String.valueOf(number)));
        values.getIsbn().ifPresent(binding.isbnInput::setText);
        values.getAuthor().ifPresent(binding.authorInput::setText);
        values.getType().ifPresent(this::showType);
        values.getOwned().ifPresent(binding.ownedCheckbox::setChecked);
        values.getRead().ifPresent(binding.readCheckbox::setChecked);
        requireActivity().invalidateMenu();
    }

    private void showType(BookType type) {
        binding.typeInput.setText(getString(Labels.of(type)), false);
    }

    private void showCover(Optional<String> cover) {
        CoverLoader.load(binding.cover, cover);
        binding.removeCoverButton.setVisibility(cover.isPresent() ? View.VISIBLE : View.GONE);
    }

    private VolumeForm readForm() {
        return VolumeForm.builder()
                .seriesTitle(textOf(binding.seriesInput.getText()))
                .volumeTitle(textOf(binding.titleInput.getText()))
                .numberText(textOf(binding.numberInput.getText()))
                .isbnText(textOf(binding.isbnInput.getText()))
                .author(textOf(binding.authorInput.getText()))
                .type(Labels.bookTypeFromLabel(requireContext(),
                        textOf(binding.typeInput.getText())))
                .owned(binding.ownedCheckbox.isChecked())
                .read(binding.readCheckbox.isChecked())
                .build();
    }

    private static String textOf(CharSequence text) {
        return text == null ? "" : text.toString();
    }

    private void showErrors(Set<VolumeFormError> errors) {
        binding.seriesLayout.setError(errors.contains(VolumeFormError.MISSING_TITLE)
                ? getString(R.string.error_title_required) : null);
        binding.numberLayout.setError(errors.contains(VolumeFormError.INVALID_NUMBER)
                ? getString(R.string.error_number_invalid) : null);
        binding.isbnLayout.setError(errors.contains(VolumeFormError.INVALID_ISBN)
                ? getString(R.string.error_isbn_invalid) : null);
        if (errors.contains(VolumeFormError.READ_WITHOUT_OWNED)) {
            binding.readCheckbox.setError(getString(R.string.error_read_without_owned));
        } else {
            binding.readCheckbox.setError(null);
        }
    }

    private void proposeAttach(Series series) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.attach_title)
                .setMessage(getString(R.string.attach_message, series.getTitle()))
                .setPositiveButton(R.string.attach_confirm, (dialog, which) ->
                        viewModel.confirmAttach(series))
                .setNegativeButton(R.string.attach_decline, (dialog, which) ->
                        viewModel.declineAttach())
                .setCancelable(false)
                .show();
    }

    private void confirmDeletion() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_volume_title)
                .setMessage(R.string.delete_volume_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> viewModel.delete())
                .show();
    }

    /** After saving, show the series that contains the volume. */
    private void onSaved(long seriesId) {
        NavController navController = NavHostFragment.findNavController(this);
        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.seriesListFragment, false)
                .setLaunchSingleTop(true)
                .build();
        navController.navigate(R.id.seriesDetailFragment, SeriesDetailFragment.args(seriesId),
                options);
    }

    private void setScreenTitle(int titleId) {
        ActionBar actionBar = ((AppCompatActivity) requireActivity()).getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(titleId);
        }
    }
}
