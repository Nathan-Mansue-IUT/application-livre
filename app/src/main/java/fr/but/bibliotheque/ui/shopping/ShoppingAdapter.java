package fr.but.bibliotheque.ui.shopping;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.ItemShoppingBinding;
import fr.but.bibliotheque.domain.model.ShoppingItem;
import fr.but.bibliotheque.domain.model.ShoppingReason;
import java.util.function.Consumer;

/** Displays the volumes to buy. */
public class ShoppingAdapter extends ListAdapter<ShoppingItem, ShoppingAdapter.ShoppingHolder> {

    private static final DiffUtil.ItemCallback<ShoppingItem> DIFF =
            new DiffUtil.ItemCallback<ShoppingItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull ShoppingItem oldItem,
                        @NonNull ShoppingItem newItem) {
                    return oldItem.getSeries().getId() == newItem.getSeries().getId()
                            && oldItem.getNumber() == newItem.getNumber();
                }

                @Override
                public boolean areContentsTheSame(@NonNull ShoppingItem oldItem,
                        @NonNull ShoppingItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final Consumer<ShoppingItem> onBought;
    private final Consumer<ShoppingItem> onOpened;

    /**
     * Creates the adapter.
     *
     * @param onBought called when the user marks a volume as bought
     * @param onOpened called when the user touches a row
     */
    public ShoppingAdapter(Consumer<ShoppingItem> onBought, Consumer<ShoppingItem> onOpened) {
        super(DIFF);
        this.onBought = onBought;
        this.onOpened = onOpened;
    }

    @NonNull
    @Override
    public ShoppingHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ShoppingHolder(ItemShoppingBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ShoppingHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** Row of a volume to buy. */
    final class ShoppingHolder extends RecyclerView.ViewHolder {

        private final ItemShoppingBinding binding;

        ShoppingHolder(ItemShoppingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ShoppingItem item) {
            binding.seriesTitle.setText(item.getSeries().getTitle());
            int reasonId = item.getReason() == ShoppingReason.MISSING
                    ? R.string.shopping_reason_missing : R.string.shopping_reason_next;
            binding.volume.setText(itemView.getContext().getString(reasonId, item.getNumber()));
            binding.getRoot().setActivated(item.getReason() == ShoppingReason.MISSING);
            binding.boughtButton.setOnClickListener(view -> onBought.accept(item));
            binding.getRoot().setOnClickListener(view -> onOpened.accept(item));
        }
    }
}
