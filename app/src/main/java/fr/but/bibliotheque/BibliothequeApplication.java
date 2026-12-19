package fr.but.bibliotheque;

import android.app.Application;
import fr.but.bibliotheque.di.AppContainer;

/** Application entry point, owning the dependency container. */
public class BibliothequeApplication extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
    }

    /** @return the objects shared by every screen */
    public AppContainer getContainer() {
        return container;
    }
}
