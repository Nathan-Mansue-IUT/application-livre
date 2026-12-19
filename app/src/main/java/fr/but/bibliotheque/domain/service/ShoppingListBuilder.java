package fr.but.bibliotheque.domain.service;

import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.ShoppingItem;
import fr.but.bibliotheque.domain.model.ShoppingReason;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;

/**
 * Builds the shopping list: missing volumes plus the next volume of every started series that
 * is not complete yet.
 */
public class ShoppingListBuilder {

    private static final Comparator<SeriesSummary> BY_TITLE = Comparator.comparing(
            summary -> summary.getSeries().getTitle(), String.CASE_INSENSITIVE_ORDER);

    /**
     * Builds the list.
     *
     * @param summaries the summaries of every series
     * @return the volumes to buy, grouped by series title then sorted by number
     */
    public List<ShoppingItem> build(List<SeriesSummary> summaries) {
        List<SeriesSummary> sorted = new ArrayList<>(summaries);
        sorted.sort(BY_TITLE);
        List<ShoppingItem> items = new ArrayList<>();
        for (SeriesSummary summary : sorted) {
            addMissingVolumes(summary, items);
            addNextVolume(summary, items);
        }
        return Collections.unmodifiableList(items);
    }

    private void addMissingVolumes(SeriesSummary summary, List<ShoppingItem> items) {
        for (int number : summary.getMissingNumbers()) {
            items.add(new ShoppingItem(summary.getSeries(), number, ShoppingReason.MISSING));
        }
    }

    private void addNextVolume(SeriesSummary summary, List<ShoppingItem> items) {
        OptionalInt lastOwned = summary.getLastOwnedNumber();
        if (!lastOwned.isPresent()) {
            return;
        }
        int next = lastOwned.getAsInt() + 1;
        if (isPublished(summary.getSeries(), next)) {
            items.add(new ShoppingItem(summary.getSeries(), next, ShoppingReason.NEXT));
        }
    }

    private boolean isPublished(Series series, int number) {
        OptionalInt total = series.getTotalVolumes();
        return !total.isPresent() || number <= total.getAsInt();
    }
}
