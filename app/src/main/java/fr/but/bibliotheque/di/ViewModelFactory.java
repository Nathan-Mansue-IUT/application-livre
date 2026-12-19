package fr.but.bibliotheque.di;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import fr.but.bibliotheque.BibliothequeApplication;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Creates the ViewModels with their dependencies (manual dependency injection). */
public final class ViewModelFactory implements ViewModelProvider.Factory {

    private final Map<Class<? extends ViewModel>, Supplier<? extends ViewModel>> creators =
            new HashMap<>();

    /**
     * Gives the factory of the application.
     *
     * @param fragment any attached fragment
     * @return the shared factory
     */
    public static ViewModelFactory from(Fragment fragment) {
        BibliothequeApplication application =
                (BibliothequeApplication) fragment.requireActivity().getApplication();
        return application.getContainer().getViewModelFactory();
    }

    /**
     * Declares how to create a ViewModel.
     *
     * @param type the ViewModel class
     * @param creator builds a new instance
     * @param <T> the ViewModel type
     */
    public <T extends ViewModel> void register(Class<T> type, Supplier<T> creator) {
        creators.put(type, creator);
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        Supplier<? extends ViewModel> creator = creators.get(modelClass);
        if (creator == null) {
            throw new IllegalArgumentException("Unknown ViewModel " + modelClass.getName());
        }
        return modelClass.cast(creator.get());
    }
}
