package fr.but.bibliotheque.data.async;

/**
 * Receives the outcome of an asynchronous operation, always on the main thread.
 *
 * @param <T> the type of the result
 */
public interface ResultCallback<T> {

    /** @param result the result of the operation */
    void onSuccess(T result);

    /** @param error the reason of the failure */
    void onError(Exception error);
}
