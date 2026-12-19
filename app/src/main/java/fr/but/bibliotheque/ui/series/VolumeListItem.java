package fr.but.bibliotheque.ui.series;

import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * A row of the series detail: either a recorded volume, or a missing number that has no volume
 * recorded yet. Missing volumes are highlighted.
 */
public final class VolumeListItem {

    private final int number;
    private final Volume volume;
    private final boolean missing;

    private VolumeListItem(int number, Volume volume, boolean missing) {
        this.number = number;
        this.volume = volume;
        this.missing = missing;
    }

    /**
     * Builds the rows of a series: its volumes plus a placeholder for every missing number.
     *
     * @param summary the series progress
     * @return the rows sorted by volume number
     */
    public static List<VolumeListItem> fromSummary(SeriesSummary summary) {
        Set<Integer> missingNumbers = new HashSet<>(summary.getMissingNumbers());
        Set<Integer> recordedNumbers = new HashSet<>();
        List<VolumeListItem> items = new ArrayList<>();
        for (Volume volume : summary.getVolumes()) {
            recordedNumbers.add(volume.getNumber());
            items.add(new VolumeListItem(volume.getNumber(), volume,
                    missingNumbers.contains(volume.getNumber())));
        }
        for (int number : missingNumbers) {
            if (!recordedNumbers.contains(number)) {
                items.add(new VolumeListItem(number, null, true));
            }
        }
        items.sort(Comparator.comparingInt(VolumeListItem::getNumber));
        return Collections.unmodifiableList(items);
    }

    public int getNumber() {
        return number;
    }

    /** @return the recorded volume, empty for a missing number without record */
    public Optional<Volume> getVolume() {
        return Optional.ofNullable(volume);
    }

    /** @return {@code true} if this number lies in a gap of the collection */
    public boolean isMissing() {
        return missing;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VolumeListItem)) {
            return false;
        }
        VolumeListItem that = (VolumeListItem) other;
        return number == that.number && missing == that.missing
                && Objects.equals(volume, that.volume);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, volume, missing);
    }
}
