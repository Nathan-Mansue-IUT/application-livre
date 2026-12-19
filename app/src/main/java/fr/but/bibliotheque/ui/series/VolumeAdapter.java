package fr.but.bibliotheque.ui.series;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.ItemVolumeBinding;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.Optional;

/** Displays the volumes of a series with their owned / read / missing state. */
public class VolumeAdapter extends ListAdapter<VolumeListItem, VolumeAdapter.VolumeHolder> {

    /** Reactions to the user actions on a row. */
    public interface Listener {

        /** @param item the touched row */
        void onItemClicked(VolumeListItem item);

        /** @param item the missing row the user marked as bought */
        void onMarkOwned(VolumeListItem item);

        /**
         * @param volume the volume
         * @param owned the new ownership state
         */
        void onOwnedChanged(Volume volume, boolean owned);

        /**
         * @param volume the volume
         * @param read the new reading state
         */
        void onReadChanged(Volume volume, boolean read);
    }

    private static final DiffUtil.ItemCallback<VolumeListItem> DIFF =
            new DiffUtil.ItemCallback<VolumeListItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull VolumeListItem oldItem,
                        @NonNull VolumeListItem newItem) {
                    return oldItem.getNumber() == newItem.getNumber();
                }

                @Override
                public boolean areContentsTheSame(@NonNull VolumeListItem oldItem,
                        @NonNull VolumeListItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final Listener listener;

    /** @param listener receives the user actions */
    public VolumeAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VolumeHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VolumeHolder(ItemVolumeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VolumeHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** Row of a volume. */
    final class VolumeHolder extends RecyclerView.ViewHolder {

        private final ItemVolumeBinding binding;

        VolumeHolder(ItemVolumeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(VolumeListItem item) {
            binding.getRoot().setOnClickListener(view -> listener.onItemClicked(item));
            binding.number.setText(itemView.getContext().getString(R.string.volume_number,
                    item.getNumber()));
            binding.getRoot().setActivated(item.isMissing());
            binding.missingChip.setVisibility(item.isMissing() ? View.VISIBLE : View.GONE);
            Optional<Volume> volume = item.getVolume();
            binding.title.setText(volume.flatMap(Volume::getTitle).orElse(""));
            binding.title.setVisibility(binding.title.length() == 0 ? View.GONE : View.VISIBLE);
            binding.markOwnedButton.setOnClickListener(view -> listener.onMarkOwned(item));
            binding.markOwnedButton.setVisibility(item.isMissing() ? View.VISIBLE : View.GONE);
            bindCheckboxes(volume);
        }

        private void bindCheckboxes(Optional<Volume> volume) {
            binding.ownedCheckbox.setOnCheckedChangeListener(null);
            binding.readCheckbox.setOnCheckedChangeListener(null);
            binding.checkboxes.setVisibility(volume.isPresent() ? View.VISIBLE : View.GONE);
            if (!volume.isPresent()) {
                return;
            }
            Volume current = volume.get();
            binding.ownedCheckbox.setChecked(current.isOwned());
            binding.readCheckbox.setChecked(current.isRead());
            binding.readCheckbox.setEnabled(current.isOwned());
            binding.ownedCheckbox.setOnCheckedChangeListener(
                    (button, checked) -> listener.onOwnedChanged(current, checked));
            binding.readCheckbox.setOnCheckedChangeListener(
                    (button, checked) -> listener.onReadChanged(current, checked));
        }
    }
}
