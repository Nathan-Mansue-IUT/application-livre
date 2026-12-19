package fr.but.bibliotheque.ui.common;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import fr.but.bibliotheque.data.async.ResultCallback;
import java.util.function.Consumer;

/** Common behaviour of the ViewModels: one-shot messages and uniform error handling. */
public abstract class BaseViewModel extends ViewModel {

    private final MutableLiveData<Event<UiMessage>> message = new MutableLiveData<>();

    /** @return the messages to show once, in a Snackbar */
    public LiveData<Event<UiMessage>> getMessage() {
        return message;
    }

    protected void showMessage(@StringRes int textId, Object... arguments) {
        message.setValue(new Event<>(new UiMessage(textId, arguments)));
    }

    /**
     * Builds a callback running an action on success and showing a clear message on failure.
     *
     * @param action what to do with the result
     * @param <T> the type of the result
     * @return the callback
     */
    protected <T> ResultCallback<T> onSuccess(Consumer<T> action) {
        return new ResultCallback<T>() {
            @Override
            public void onSuccess(T result) {
                action.accept(result);
            }

            @Override
            public void onError(Exception error) {
                showMessage(ErrorMessages.forError(error));
            }
        };
    }
}
