package fr.but.bibliotheque.di;

import android.content.Context;
import fr.but.bibliotheque.data.async.TaskRunner;
import fr.but.bibliotheque.data.backup.BackupRepository;
import fr.but.bibliotheque.data.backup.JsonBackupRepository;
import fr.but.bibliotheque.data.image.CoverImageStore;
import fr.but.bibliotheque.data.image.LocalCoverImageStore;
import fr.but.bibliotheque.data.local.AppDatabase;
import fr.but.bibliotheque.data.remote.BookMetadataProvider;
import fr.but.bibliotheque.data.remote.GoogleBooksApi;
import fr.but.bibliotheque.data.remote.GoogleBooksMapper;
import fr.but.bibliotheque.data.remote.GoogleBooksMetadataProvider;
import fr.but.bibliotheque.data.repository.LibraryRepositories;
import fr.but.bibliotheque.data.repository.RoomSeriesRepository;
import fr.but.bibliotheque.data.repository.RoomVolumeRepository;
import fr.but.bibliotheque.data.repository.SeriesRepository;
import fr.but.bibliotheque.domain.isbn.VolumeTitleParser;
import fr.but.bibliotheque.ui.home.SeriesListViewModel;
import fr.but.bibliotheque.ui.series.SeriesDetailViewModel;
import fr.but.bibliotheque.ui.series.SeriesEditViewModel;
import fr.but.bibliotheque.ui.settings.SettingsViewModel;
import fr.but.bibliotheque.ui.shopping.ShoppingListViewModel;
import fr.but.bibliotheque.ui.volume.VolumeEditViewModel;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Builds the object graph of the application once. It is the only class that knows the
 * concrete implementations: every other class depends on interfaces.
 */
public final class AppContainer {

    private final ViewModelFactory viewModelFactory = new ViewModelFactory();

    /** @param context the application context */
    public AppContainer(Context context) {
        TaskRunner taskRunner = TaskRunner.createDefault();
        AppDatabase database = AppDatabase.create(context);
        SeriesRepository seriesRepository =
                new RoomSeriesRepository(database.seriesDao(), taskRunner);
        LibraryRepositories repositories = new LibraryRepositories(seriesRepository,
                new RoomVolumeRepository(database, taskRunner));
        BookMetadataProvider metadataProvider = createMetadataProvider();
        CoverImageStore coverStore = new LocalCoverImageStore(context.getContentResolver(),
                context.getFilesDir(), taskRunner);
        BackupRepository backupRepository = new JsonBackupRepository(
                context.getContentResolver(), database, taskRunner);

        viewModelFactory.register(SeriesListViewModel.class,
                () -> new SeriesListViewModel(seriesRepository));
        viewModelFactory.register(SeriesDetailViewModel.class,
                () -> new SeriesDetailViewModel(repositories));
        viewModelFactory.register(SeriesEditViewModel.class,
                () -> new SeriesEditViewModel(seriesRepository));
        viewModelFactory.register(VolumeEditViewModel.class,
                () -> new VolumeEditViewModel(repositories, metadataProvider, coverStore));
        viewModelFactory.register(ShoppingListViewModel.class,
                () -> new ShoppingListViewModel(repositories));
        viewModelFactory.register(SettingsViewModel.class,
                () -> new SettingsViewModel(backupRepository));
    }

    public ViewModelFactory getViewModelFactory() {
        return viewModelFactory;
    }

    private static BookMetadataProvider createMetadataProvider() {
        GoogleBooksApi api = new Retrofit.Builder()
                .baseUrl(GoogleBooksApi.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GoogleBooksApi.class);
        return new GoogleBooksMetadataProvider(api, new GoogleBooksMapper(new VolumeTitleParser()));
    }
}
