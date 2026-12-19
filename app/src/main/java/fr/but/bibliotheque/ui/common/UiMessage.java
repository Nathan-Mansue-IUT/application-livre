package fr.but.bibliotheque.ui.common;

import android.content.Context;
import androidx.annotation.StringRes;
import java.util.Arrays;

/** A text to show to the user, kept as a resource so that ViewModels need no Context. */
public final class UiMessage {

    private final int textId;
    private final Object[] arguments;

    /**
     * Creates a message.
     *
     * @param textId the string resource
     * @param arguments the values of its placeholders
     */
    public UiMessage(@StringRes int textId, Object... arguments) {
        this.textId = textId;
        this.arguments = arguments.clone();
    }

    @StringRes
    public int getTextId() {
        return textId;
    }

    /**
     * Builds the text.
     *
     * @param context gives access to the resources
     * @return the translated text
     */
    public String resolve(Context context) {
        return context.getString(textId, arguments);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof UiMessage)) {
            return false;
        }
        UiMessage that = (UiMessage) other;
        return textId == that.textId && Arrays.equals(arguments, that.arguments);
    }

    @Override
    public int hashCode() {
        return 31 * textId + Arrays.hashCode(arguments);
    }
}
