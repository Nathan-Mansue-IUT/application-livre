package fr.but.bibliotheque.ui.shopping;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.data.repository.LibraryRepositories;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.ShoppingItem;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.domain.service.SeriesProgressCalculator;
import fr.but.bibliotheque.domain.service.ShoppingListBuilder;
import fr.but.bibliotheque.ui.common.BaseViewModel;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** State of the shopping list: missing volumes and next volumes to buy (F25). */
public class ShoppingListViewModel extends BaseViewModel {

    private final LibraryRepositories repositories;
    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();
    private final ShoppingListBuilder listBuilder = new ShoppingListBuilder();
    private final MediatorLiveData<List<ShoppingItem>> items = new MediatorLiveData<>();

    private List<SeriesWithVolumes> library = Collections.emptyList();

    /** @param repositories give access to the series and volumes */
    public ShoppingListViewModel(LibraryRepositories repositories) {
        this.repositories = repositories;
        items.addSource(repositories.series().observeAll(), this::onLibraryChanged);
    }

    public LiveData<List<ShoppingItem>> getItems() {
        return items;
    }

    /**
     * Records a volume of the list as bought.
     *
     * @param item the bought volume
     */
    public void markAsBought(ShoppingItem item) {
        Volume bought = findRecordedVolume(item)
                .map(volume -> volume.withOwned(true))
                .orElseGet(() -> Volume.builder(item.getNumber())
                        .seriesId(item.getSeries().getId())
                        .build());
        repositories.volumes().save(bought, onSuccess(id -> showMessage(R.string.shopping_bought,
                item.getSeries().getTitle(), item.getNumber())));
    }

    private Optional<Volume> findRecordedVolume(ShoppingItem item) {
        return library.stream()
                .filter(content -> content.getSeries().getId() == item.getSeries().getId())
                .flatMap(content -> content.getVolumes().stream())
                .filter(volume -> volume.getNumber() == item.getNumber())
                .findFirst();
    }

    private void onLibraryChanged(List<SeriesWithVolumes> newLibrary) {
        library = newLibrary;
        items.setValue(listBuilder.build(calculator.summarizeAll(newLibrary)));
    }
}
