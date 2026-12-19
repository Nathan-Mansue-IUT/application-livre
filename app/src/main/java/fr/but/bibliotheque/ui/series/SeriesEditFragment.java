package fr.but.bibliotheque.ui.series;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.FragmentSeriesEditBinding;
import fr.but.bibliotheque.di.ViewModelFactory;
import fr.but.bibliotheque.domain.form.SeriesForm;
import fr.but.bibliotheque.domain.form.SeriesFormError;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.ui.common.Labels;
import fr.but.bibliotheque.ui.common.Messages;
import java.util.OptionalInt;
import java.util.Set;

/** Form creating or editing a series. */
public class SeriesEditFragment extends Fragment {

    private static final String ARG_SERIES_ID = "seriesId";

    private FragmentSeriesEditBinding binding;
    private SeriesEditViewModel viewModel;

    /** @return the navigation arguments to create a series */
    public static Bundle argsForNew() {
        return argsForEdit(Series.NO_ID);
    }

    /**
     * Builds the navigation arguments to edit a series.
     *
     * @param seriesId the series to edit
     * @return the arguments
     */
    public static Bundle argsForEdit(long seriesId) {
        Bundle args = new Bundle();
        args.putLong(ARG_SERIES_ID, seriesId);
        return args;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSeriesEditBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.typeInput.setSimpleItems(Labels.bookTypes(requireContext()));
        if (savedInstanceState == null) {
            showType(BookType.MANGA);
        }
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this))
                .get(SeriesEditViewModel.class);
        viewModel.start(requireArguments().getLong(ARG_SERIES_ID, Series.NO_ID));
        viewModel.getLoadedSeries().observe(getViewLifecycleOwner(),
                event -> event.consume().ifPresent(this::fillForm));
        viewModel.getErrors().observe(getViewLifecycleOwner(), this::showErrors);
        viewModel.getSaved().observe(getViewLifecycleOwner(),
                event -> event.consume().ifPresent(this::onSaved));
        Messages.observe(this, viewModel.getMessage());
        binding.saveButton.setOnClickListener(button -> viewModel.save(readForm()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void fillForm(Series series) {
        binding.titleInput.setText(series.getTitle());
        binding.authorInput.setText(series.getAuthor());
        showType(series.getType());
        OptionalInt total = series.getTotalVolumes();
        binding.totalInput.setText(total.isPresent() ? String.valueOf(total.getAsInt()) : "");
    }

    private void showType(BookType type) {
        binding.typeInput.setText(getString(Labels.of(type)), false);
    }

    private SeriesForm readForm() {
        return SeriesForm.builder()
                .title(textOf(binding.titleInput.getText()))
                .author(textOf(binding.authorInput.getText()))
                .type(Labels.bookTypeFromLabel(requireContext(),
                        textOf(binding.typeInput.getText())))
                .totalText(textOf(binding.totalInput.getText()))
                .build();
    }

    private static String textOf(CharSequence text) {
        return text == null ? "" : text.toString();
    }

    private void showErrors(Set<SeriesFormError> errors) {
        binding.titleLayout.setError(errors.contains(SeriesFormError.MISSING_TITLE)
                ? getString(R.string.error_series_title_required) : null);
        if (errors.contains(SeriesFormError.INVALID_TOTAL)) {
            binding.totalLayout.setError(getString(R.string.error_total_invalid));
        } else if (errors.contains(SeriesFormError.TOTAL_BELOW_RECORDED_VOLUMES)) {
            binding.totalLayout.setError(getString(R.string.error_total_below_volumes));
        } else {
            binding.totalLayout.setError(null);
        }
    }

    /** A new series opens its detail screen; an edited one goes back to it. */
    private void onSaved(long seriesId) {
        NavController navController = NavHostFragment.findNavController(this);
        if (viewModel.isEditing()) {
            navController.navigateUp();
            return;
        }
        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.seriesEditFragment, true)
                .build();
        navController.navigate(R.id.seriesDetailFragment, SeriesDetailFragment.args(seriesId),
                options);
    }
}
