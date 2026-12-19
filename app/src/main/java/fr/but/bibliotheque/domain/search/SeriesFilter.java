package fr.but.bibliotheque.domain.search;

import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.ReadingState;
import fr.but.bibliotheque.domain.model.SeriesStatus;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.domain.util.Texts;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Search and filter criteria of the home screen. An absent criterion accepts every series.
 *
 * <p>Instances are immutable: every {@code with...} method returns a new filter.
 */
public final class SeriesFilter {

    private static final SeriesFilter NONE = new SeriesFilter("", null, null, null);

    private final String query;
    private final BookType type;
    private final SeriesStatus status;
    private final ReadingState readingState;

    private SeriesFilter(String query, BookType type, SeriesStatus status,
            ReadingState readingState) {
        this.query = query;
        this.type = type;
        this.status = status;
        this.readingState = readingState;
    }

    /** @return a filter accepting every series */
    public static SeriesFilter none() {
        return NONE;
    }

    /**
     * @param newQuery text searched in series titles, authors and volume titles
     * @return a copy using this text
     */
    public SeriesFilter withQuery(String newQuery) {
        return new SeriesFilter(Texts.trimToEmpty(newQuery), type, status, readingState);
    }

    /** @param newType the accepted type, empty for every type */
    public SeriesFilter withType(Optional<BookType> newType) {
        return new SeriesFilter(query, newType.orElse(null), status, readingState);
    }

    /** @param newStatus the accepted status, empty for every status */
    public SeriesFilter withStatus(Optional<SeriesStatus> newStatus) {
        return new SeriesFilter(query, type, newStatus.orElse(null), readingState);
    }

    /** @param newState the accepted reading state, empty for every state */
    public SeriesFilter withReadingState(Optional<ReadingState> newState) {
        return new SeriesFilter(query, type, status, newState.orElse(null));
    }

    public String getQuery() {
        return query;
    }

    public Optional<BookType> getType() {
        return Optional.ofNullable(type);
    }

    public Optional<SeriesStatus> getStatus() {
        return Optional.ofNullable(status);
    }

    public Optional<ReadingState> getReadingState() {
        return Optional.ofNullable(readingState);
    }

    /** @return {@code true} if at least one filter other than the text query is active */
    public boolean hasActiveFilters() {
        return type != null || status != null || readingState != null;
    }

    /**
     * Keeps the summaries accepted by this filter.
     *
     * @param summaries the summaries to filter
     * @return the accepted summaries, in the same order
     */
    public List<SeriesSummary> apply(List<SeriesSummary> summaries) {
        return summaries.stream().filter(this::matches).collect(Collectors.toList());
    }

    /**
     * Tells whether a series meets every criterion.
     *
     * @param summary the series to test
     * @return {@code true} if the series is accepted
     */
    public boolean matches(SeriesSummary summary) {
        return (type == null || summary.getSeries().getType() == type)
                && (status == null || summary.getStatus() == status)
                && (readingState == null || summary.getReadingState() == readingState)
                && matchesQuery(summary);
    }

    private boolean matchesQuery(SeriesSummary summary) {
        if (query.isEmpty()) {
            return true;
        }
        String key = Texts.searchKey(query);
        return contains(summary.getSeries().getTitle(), key)
                || contains(summary.getSeries().getAuthor(), key)
                || summary.getVolumes().stream().anyMatch(volume -> volumeMatches(volume, key));
    }

    private boolean volumeMatches(Volume volume, String key) {
        return volume.getTitle().map(title -> contains(title, key)).orElse(false);
    }

    private static boolean contains(String text, String key) {
        return Texts.searchKey(text).contains(key);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesFilter)) {
            return false;
        }
        SeriesFilter that = (SeriesFilter) other;
        return query.equals(that.query)
                && type == that.type
                && status == that.status
                && readingState == that.readingState;
    }

    @Override
    public int hashCode() {
        return Objects.hash(query, type, status, readingState);
    }
}
