package fr.but.bibliotheque.ui.home;

import android.content.Context;
import android.content.res.Resources;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.ui.common.Labels;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/** Builds the French texts describing the progress of a series. */
public class SeriesSummaryFormatter {

    private static final int PERCENT = 100;
    private static final String NUMBER_SEPARATOR = ", ";

    private final Context context;
    private final Resources resources;

    /** @param context gives access to the resources */
    public SeriesSummaryFormatter(Context context) {
        this.context = context;
        this.resources = context.getResources();
    }

    /** @return "5 / 10 tomes possédés" or "5 tomes possédés · en cours" */
    public String ownedText(SeriesSummary summary) {
        int owned = summary.getOwnedCount();
        OptionalInt total = summary.getSeries().getTotalVolumes();
        if (total.isPresent()) {
            return resources.getQuantityString(R.plurals.owned_out_of_total, total.getAsInt(),
                    owned, total.getAsInt());
        }
        return resources.getQuantityString(R.plurals.owned_ongoing, owned, owned);
    }

    /** @return "3 tomes lus" */
    public String readText(SeriesSummary summary) {
        int read = summary.getReadCount();
        return resources.getQuantityString(R.plurals.read_count, read, read);
    }

    /** @return "Vous en êtes au tome 12" or "Aucun tome possédé" */
    public String positionText(SeriesSummary summary) {
        OptionalInt last = summary.getLastOwnedNumber();
        return last.isPresent()
                ? context.getString(R.string.series_position, last.getAsInt())
                : context.getString(R.string.series_position_none);
    }

    /** @return "Prochain à lire : tome 4" or "Tous vos tomes sont lus" */
    public String nextToReadText(SeriesSummary summary) {
        OptionalInt next = summary.getNextToRead();
        return next.isPresent()
                ? context.getString(R.string.series_next_to_read, next.getAsInt())
                : context.getString(R.string.series_next_to_read_none);
    }

    /** @return "Tomes manquants : 3, 7", empty when nothing is missing */
    public String missingText(SeriesSummary summary) {
        List<Integer> missing = summary.getMissingNumbers();
        if (missing.isEmpty()) {
            return "";
        }
        StringBuilder numbers = new StringBuilder();
        for (Integer number : missing) {
            if (numbers.length() > 0) {
                numbers.append(NUMBER_SEPARATOR);
            }
            numbers.append(number);
        }
        return resources.getQuantityString(R.plurals.series_missing, missing.size(),
                numbers.toString());
    }

    /** @return "Manga · Terminée" */
    public String typeAndStatusText(SeriesSummary summary) {
        return context.getString(R.string.series_type_and_status,
                context.getString(Labels.of(summary.getSeries().getType())),
                context.getString(Labels.of(summary.getStatus())));
    }

    /**
     * @param summary the series
     * @return the owned share in percent, empty when the total is unknown
     */
    public OptionalInt progressPercent(SeriesSummary summary) {
        OptionalDouble progress = summary.getProgress();
        return progress.isPresent()
                ? OptionalInt.of((int) Math.round(progress.getAsDouble() * PERCENT))
                : OptionalInt.empty();
    }
}
