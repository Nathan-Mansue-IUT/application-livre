package fr.but.bibliotheque.ui.common;

import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import com.google.android.material.snackbar.Snackbar;

/** Shows the messages emitted by a ViewModel. */
public final class Messages {

    private Messages() {
    }

    /**
     * Displays every message in a Snackbar while the fragment view is alive.
     *
     * @param fragment the screen
     * @param messages the messages of its ViewModel
     */
    public static void observe(Fragment fragment, LiveData<Event<UiMessage>> messages) {
        messages.observe(fragment.getViewLifecycleOwner(), event -> event.consume()
                .ifPresent(message -> show(fragment, message)));
    }

    private static void show(Fragment fragment, UiMessage message) {
        View view = fragment.getView();
        if (view != null) {
            Snackbar.make(view, message.resolve(fragment.requireContext()),
                    Snackbar.LENGTH_LONG).show();
        }
    }
}
