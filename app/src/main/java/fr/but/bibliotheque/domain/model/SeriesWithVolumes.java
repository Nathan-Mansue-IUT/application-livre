package fr.but.bibliotheque.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** A series together with its volumes, sorted by volume number. */
public final class SeriesWithVolumes {

    private final Series series;
    private final List<Volume> volumes;

    /**
     * Creates the aggregate.
     *
     * @param series the series
     * @param volumes its volumes, in any order
     */
    public SeriesWithVolumes(Series series, List<Volume> volumes) {
        this.series = Objects.requireNonNull(series, "series");
        List<Volume> sorted = new ArrayList<>(volumes);
        sorted.sort(Comparator.comparingInt(Volume::getNumber));
        this.volumes = Collections.unmodifiableList(sorted);
    }

    public Series getSeries() {
        return series;
    }

    /** @return the volumes sorted by number, unmodifiable */
    public List<Volume> getVolumes() {
        return volumes;
    }

    /**
     * Picks the cover to display: the series cover, otherwise the cover of the lowest volume.
     *
     * @return the cover address, empty if no cover is known
     */
    public Optional<String> findDisplayCover() {
        if (series.getCoverUrl().isPresent()) {
            return series.getCoverUrl();
        }
        for (Volume volume : volumes) {
            if (volume.getCoverUrl().isPresent()) {
                return volume.getCoverUrl();
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesWithVolumes)) {
            return false;
        }
        SeriesWithVolumes that = (SeriesWithVolumes) other;
        return series.equals(that.series) && volumes.equals(that.volumes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(series, volumes);
    }
}
