package fr.but.bibliotheque.ui.shopping;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.FragmentShoppingListBinding;
import fr.but.bibliotheque.di.ViewModelFactory;
import fr.but.bibliotheque.domain.model.ShoppingItem;
import fr.but.bibliotheque.ui.common.Messages;
import fr.but.bibliotheque.ui.series.SeriesDetailFragment;

/** "À acheter" screen listing the missing and next volumes of every series. */
public class ShoppingListFragment extends Fragment {

    private FragmentShoppingListBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentShoppingListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ShoppingListViewModel viewModel = new ViewModelProvider(this, ViewModelFactory.from(this))
                .get(ShoppingListViewModel.class);
        ShoppingAdapter adapter = new ShoppingAdapter(viewModel::markAsBought, this::openSeries);
        binding.shoppingList.setAdapter(adapter);
        viewModel.getItems().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items);
            binding.emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });
        Messages.observe(this, viewModel.getMessage());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void openSeries(ShoppingItem item) {
        NavHostFragment.findNavController(this).navigate(R.id.seriesDetailFragment,
                SeriesDetailFragment.args(item.getSeries().getId()));
    }
}
