package fr.but.bibliotheque.ui.common;

import java.util.Optional;

/**
 * A value exposed through LiveData that must be handled only once (a message, a navigation),
 * even if the screen is recreated.
 *
 * @param <T> the type of the content
 */
public final class Event<T> {

    private final T content;
    private boolean handled;

    /** @param content the value to deliver */
    public Event(T content) {
        this.content = content;
    }

    /** @return the content the first time, empty afterwards */
    public Optional<T> consume() {
        if (handled) {
            return Optional.empty();
        }
        handled = true;
        return Optional.of(content);
    }

    /** @return the content, whether it was handled or not (for tests) */
    public T peek() {
        return content;
    }
}
