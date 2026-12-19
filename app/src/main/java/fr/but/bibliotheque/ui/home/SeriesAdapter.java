package fr.but.bibliotheque.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import fr.but.bibliotheque.databinding.ItemSeriesGridBinding;
import fr.but.bibliotheque.databinding.ItemSeriesListBinding;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.ui.common.CoverLoader;
import java.util.OptionalInt;
import java.util.function.Consumer;

/** Displays the series of the home screen, as a list or as a grid. */
public class SeriesAdapter extends ListAdapter<SeriesSummary, RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_LIST = 0;
    private static final int VIEW_TYPE_GRID = 1;

    private static final DiffUtil.ItemCallback<SeriesSummary> DIFF =
            new DiffUtil.ItemCallback<SeriesSummary>() {
                @Override
                public boolean areItemsTheSame(@NonNull SeriesSummary oldItem,
                        @NonNull SeriesSummary newItem) {
                    return oldItem.getSeries().getId() == newItem.getSeries().getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull SeriesSummary oldItem,
                        @NonNull SeriesSummary newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final SeriesSummaryFormatter formatter;
    private final Consumer<SeriesSummary> onSeriesClicked;
    private boolean gridLayout;

    /**
     * Creates the adapter.
     *
     * @param formatter builds the progress texts
     * @param onSeriesClicked called when a series is touched
     */
    public SeriesAdapter(SeriesSummaryFormatter formatter,
            Consumer<SeriesSummary> onSeriesClicked) {
        super(DIFF);
        this.formatter = formatter;
        this.onSeriesClicked = onSeriesClicked;
    }

    /**
     * Chooses the display; the adapter must be attached again to the RecyclerView afterwards.
     *
     * @param useGrid {@code true} for the grid, {@code false} for the list
     */
    public void setGridLayout(boolean useGrid) {
        this.gridLayout = useGrid;
    }

    @Override
    public int getItemViewType(int position) {
        return gridLayout ? VIEW_TYPE_GRID : VIEW_TYPE_LIST;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_GRID) {
            return new GridHolder(ItemSeriesGridBinding.inflate(inflater, parent, false));
        }
        return new ListHolder(ItemSeriesListBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        SeriesSummary summary = getItem(position);
        holder.itemView.setOnClickListener(view -> onSeriesClicked.accept(summary));
        if (holder instanceof GridHolder) {
            ((GridHolder) holder).bind(summary);
        } else {
            ((ListHolder) holder).bind(summary);
        }
    }

    private void bindProgress(LinearProgressIndicator indicator, SeriesSummary summary) {
        OptionalInt percent = formatter.progressPercent(summary);
        indicator.setVisibility(percent.isPresent() ? View.VISIBLE : View.INVISIBLE);
        indicator.setProgress(percent.orElse(0));
    }

    /** Row of the list display. */
    private final class ListHolder extends RecyclerView.ViewHolder {

        private final ItemSeriesListBinding binding;

        ListHolder(ItemSeriesListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SeriesSummary summary) {
            CoverLoader.load(binding.cover, summary.getContent().findDisplayCover());
            binding.title.setText(summary.getSeries().getTitle());
            binding.author.setText(summary.getSeries().getAuthor());
            binding.author.setVisibility(summary.getSeries().getAuthor().isEmpty()
                    ? View.GONE : View.VISIBLE);
            binding.typeAndStatus.setText(formatter.typeAndStatusText(summary));
            binding.owned.setText(formatter.ownedText(summary));
            binding.position.setText(formatter.positionText(summary));
            String missing = formatter.missingText(summary);
            binding.missing.setText(missing);
            binding.missing.setVisibility(missing.isEmpty() ? View.GONE : View.VISIBLE);
            bindProgress(binding.progress, summary);
        }
    }

    /** Cell of the grid display. */
    private final class GridHolder extends RecyclerView.ViewHolder {

        private final ItemSeriesGridBinding binding;

        GridHolder(ItemSeriesGridBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SeriesSummary summary) {
            CoverLoader.load(binding.cover, summary.getContent().findDisplayCover());
            binding.title.setText(summary.getSeries().getTitle());
            binding.owned.setText(formatter.ownedText(summary));
            bindProgress(binding.progress, summary);
        }
    }
}
