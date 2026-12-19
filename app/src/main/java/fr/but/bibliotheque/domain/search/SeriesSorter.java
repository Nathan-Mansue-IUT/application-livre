package fr.but.bibliotheque.domain.search;

import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.util.Texts;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Sorts series summaries according to a {@link SeriesSortOrder}. */
public class SeriesSorter {

    private static final double UNKNOWN_PROGRESS = -1.0;

    private static final Comparator<SeriesSummary> BY_NAME =
            Comparator.comparing(summary -> Texts.searchKey(summary.getSeries().getTitle()));

    private static final Comparator<SeriesSummary> BY_NEWEST = Comparator
            .comparing((SeriesSummary summary) -> summary.getSeries().getCreatedAt())
            .reversed()
            .thenComparing(BY_NAME);

    private static final Comparator<SeriesSummary> BY_PROGRESS = Comparator
            .comparingDouble((SeriesSummary summary) ->
                    summary.getProgress().orElse(UNKNOWN_PROGRESS))
            .reversed()
            .thenComparing(BY_NAME);

    /**
     * Sorts the summaries without modifying the given list.
     *
     * @param summaries the summaries to sort
     * @param order the order to apply
     * @return a new sorted, unmodifiable list
     */
    public List<SeriesSummary> sort(List<SeriesSummary> summaries, SeriesSortOrder order) {
        List<SeriesSummary> sorted = new ArrayList<>(summaries);
        sorted.sort(comparatorFor(order));
        return Collections.unmodifiableList(sorted);
    }

    private Comparator<SeriesSummary> comparatorFor(SeriesSortOrder order) {
        switch (order) {
            case CREATED_AT:
                return BY_NEWEST;
            case PROGRESS:
                return BY_PROGRESS;
            case NAME:
            default:
                return BY_NAME;
        }
    }
}
