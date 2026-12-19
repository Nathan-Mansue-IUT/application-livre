package fr.but.bibliotheque.domain.model;

import java.util.Objects;

/** A volume to buy, listed in the shopping list. */
public final class ShoppingItem {

    private final Series series;
    private final int number;
    private final ShoppingReason reason;

    /**
     * Creates an item.
     *
     * @param series the series the volume belongs to
     * @param number the volume number
     * @param reason why the volume should be bought
     */
    public ShoppingItem(Series series, int number, ShoppingReason reason) {
        this.series = Objects.requireNonNull(series, "series");
        this.number = number;
        this.reason = Objects.requireNonNull(reason, "reason");
    }

    public Series getSeries() {
        return series;
    }

    public int getNumber() {
        return number;
    }

    public ShoppingReason getReason() {
        return reason;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ShoppingItem)) {
            return false;
        }
        ShoppingItem that = (ShoppingItem) other;
        return number == that.number && series.equals(that.series) && reason == that.reason;
    }

    @Override
    public int hashCode() {
        return Objects.hash(series, number, reason);
    }

    @Override
    public String toString() {
        return "ShoppingItem{" + series.getTitle() + " #" + number + ", " + reason + '}';
    }
}
