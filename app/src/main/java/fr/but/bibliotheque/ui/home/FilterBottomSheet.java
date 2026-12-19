package fr.but.bibliotheque.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.SheetFilterBinding;
import fr.but.bibliotheque.di.ViewModelFactory;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.ReadingState;
import fr.but.bibliotheque.domain.model.SeriesStatus;
import fr.but.bibliotheque.domain.search.SeriesFilter;
import fr.but.bibliotheque.ui.common.Labels;
import java.util.Optional;

/** Panel choosing the type, status and reading state filters of the home screen (F33). */
public class FilterBottomSheet extends BottomSheetDialogFragment {

    /** Tag of the panel in the fragment manager. */
    public static final String TAG = "FilterBottomSheet";

    private SheetFilterBinding binding;
    private SeriesListViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = SheetFilterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireParentFragment(), ViewModelFactory.from(this))
                .get(SeriesListViewModel.class);
        SeriesFilter filter = viewModel.getCurrentFilter();
        fillGroup(binding.typeGroup, BookType.values(), filter.getType().orElse(null));
        fillGroup(binding.statusGroup, SeriesStatus.values(), filter.getStatus().orElse(null));
        fillGroup(binding.readingGroup, ReadingState.values(),
                filter.getReadingState().orElse(null));
        ChipGroup.OnCheckedStateChangeListener listener = (group, checkedIds) -> applyFilter();
        binding.typeGroup.setOnCheckedStateChangeListener(listener);
        binding.statusGroup.setOnCheckedStateChangeListener(listener);
        binding.readingGroup.setOnCheckedStateChangeListener(listener);
        binding.resetButton.setOnClickListener(button -> {
            viewModel.clearFilters();
            dismiss();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    /** Adds an "all" chip followed by one chip per value; the chip tag holds the value. */
    private <E extends Enum<E>> void fillGroup(ChipGroup group, E[] values, E selected) {
        addChip(group, null, selected == null);
        for (E value : values) {
            addChip(group, value, value == selected);
        }
    }

    /** @param value the value of the chip, {@code null} for the "all" chip */
    private void addChip(ChipGroup group, Enum<?> value, boolean checked) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_filter, group, false);
        chip.setId(View.generateViewId());
        chip.setText(value == null ? getString(R.string.filter_all) : getString(labelOf(value)));
        chip.setTag(value);
        group.addView(chip);
        chip.setChecked(checked);
    }

    private int labelOf(Enum<?> value) {
        if (value instanceof BookType) {
            return Labels.of((BookType) value);
        }
        if (value instanceof SeriesStatus) {
            return Labels.of((SeriesStatus) value);
        }
        return Labels.of((ReadingState) value);
    }

    private void applyFilter() {
        viewModel.setFilter(viewModel.getCurrentFilter()
                .withType(selectedValue(binding.typeGroup, BookType.class))
                .withStatus(selectedValue(binding.statusGroup, SeriesStatus.class))
                .withReadingState(selectedValue(binding.readingGroup, ReadingState.class)));
    }

    private <E> Optional<E> selectedValue(ChipGroup group, Class<E> type) {
        View checked = group.findViewById(group.getCheckedChipId());
        if (checked == null || !type.isInstance(checked.getTag())) {
            return Optional.empty();
        }
        return Optional.of(type.cast(checked.getTag()));
    }
}
