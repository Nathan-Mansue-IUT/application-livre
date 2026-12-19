package fr.but.bibliotheque.ui.common;

import android.content.Context;
import androidx.annotation.StringRes;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.ReadingState;
import fr.but.bibliotheque.domain.model.SeriesStatus;

/** French labels of the domain enumerations, read from the string resources. */
public final class Labels {

    private Labels() {
    }

    @StringRes
    public static int of(BookType type) {
        switch (type) {
            case NOVEL:
                return R.string.book_type_novel;
            case MANGA:
                return R.string.book_type_manga;
            case COMIC:
                return R.string.book_type_comic;
            case OTHER:
            default:
                return R.string.book_type_other;
        }
    }

    @StringRes
    public static int of(SeriesStatus status) {
        switch (status) {
            case FINISHED:
                return R.string.status_finished;
            case COMPLETE:
                return R.string.status_complete;
            case ONGOING:
            default:
                return R.string.status_ongoing;
        }
    }

    @StringRes
    public static int of(ReadingState state) {
        switch (state) {
            case IN_PROGRESS:
                return R.string.reading_in_progress;
            case READ:
                return R.string.reading_read;
            case NOT_STARTED:
            default:
                return R.string.reading_not_started;
        }
    }

    /**
     * Lists the labels of every book type, in declaration order (for drop-down menus).
     *
     * @param context gives access to the resources
     * @return one label per {@link BookType} value
     */
    public static String[] bookTypes(Context context) {
        BookType[] types = BookType.values();
        String[] labels = new String[types.length];
        for (int index = 0; index < types.length; index++) {
            labels[index] = context.getString(of(types[index]));
        }
        return labels;
    }

    /**
     * Finds the book type of a drop-down label.
     *
     * @param context gives access to the resources
     * @param label the selected label
     * @return the matching type, {@link BookType#OTHER} if unknown
     */
    public static BookType bookTypeFromLabel(Context context, String label) {
        for (BookType type : BookType.values()) {
            if (context.getString(of(type)).equals(label)) {
                return type;
            }
        }
        return BookType.OTHER;
    }
}
