package fr.but.bibliotheque.ui.common;

import android.text.Editable;
import android.text.TextWatcher;
import java.util.function.Consumer;

/** {@link TextWatcher} reacting only once the text has changed. */
public final class SimpleTextWatcher implements TextWatcher {

    private final Consumer<String> onTextChanged;

    /** @param onTextChanged receives the new text */
    public SimpleTextWatcher(Consumer<String> onTextChanged) {
        this.onTextChanged = onTextChanged;
    }

    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
        // Only the final text matters.
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
        // Only the final text matters.
    }

    @Override
    public void afterTextChanged(Editable editable) {
        onTextChanged.accept(editable.toString());
    }
}
