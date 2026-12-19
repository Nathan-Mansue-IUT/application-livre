package fr.but.bibliotheque.ui.settings;

import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.data.backup.BackupRepository;
import fr.but.bibliotheque.ui.common.BaseViewModel;

/** State of the settings screen: export and import of the library (F41, F42). */
public class SettingsViewModel extends BaseViewModel {

    private final BackupRepository backupRepository;
    private final MutableLiveData<Boolean> working = new MutableLiveData<>(false);

    /** @param backupRepository writes and reads the export files */
    public SettingsViewModel(BackupRepository backupRepository) {
        this.backupRepository = backupRepository;
    }

    /** @return {@code true} while an export or an import is running */
    public LiveData<Boolean> isWorking() {
        return working;
    }

    /** @param destination the file chosen by the user */
    public void exportTo(Uri destination) {
        working.setValue(true);
        backupRepository.exportTo(destination,
                onSuccess(count -> showMessage(R.string.export_done, count)));
    }

    /** @param source the file chosen by the user */
    public void importFrom(Uri source) {
        working.setValue(true);
        backupRepository.importFrom(source,
                onSuccess(count -> showMessage(R.string.import_done, count)));
    }

    /** Every operation ends with a message, success or failure: the work is then over. */
    @Override
    protected void showMessage(int textId, Object... arguments) {
        working.setValue(false);
        super.showMessage(textId, arguments);
    }
}
