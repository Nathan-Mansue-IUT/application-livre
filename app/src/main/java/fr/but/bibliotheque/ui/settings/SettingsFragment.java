package fr.but.bibliotheque.ui.settings;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import fr.but.bibliotheque.BuildConfig;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.FragmentSettingsBinding;
import fr.but.bibliotheque.di.ViewModelFactory;
import fr.but.bibliotheque.ui.common.Messages;

/** Settings: export, import and information about the application. */
public class SettingsFragment extends Fragment {

    private static final String EXPORT_FILE_NAME = "ma-bibliotheque.json";
    private static final String EXPORT_MIME_TYPE = "application/json";
    private static final String[] IMPORT_MIME_TYPES =
            {"application/json", "application/octet-stream", "text/plain"};

    private FragmentSettingsBinding binding;
    private SettingsViewModel viewModel;

    private final ActivityResultLauncher<String> exportLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument(EXPORT_MIME_TYPE), this::onExportTarget);

    private final ActivityResultLauncher<String[]> importLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), this::onImportSource);

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this))
                .get(SettingsViewModel.class);
        binding.exportButton.setOnClickListener(button -> exportLauncher.launch(EXPORT_FILE_NAME));
        binding.importButton.setOnClickListener(button -> confirmImport());
        binding.version.setText(getString(R.string.settings_version, BuildConfig.VERSION_NAME));
        viewModel.isWorking().observe(getViewLifecycleOwner(), working -> {
            binding.progress.setVisibility(working ? View.VISIBLE : View.GONE);
            binding.exportButton.setEnabled(!working);
            binding.importButton.setEnabled(!working);
        });
        Messages.observe(this, viewModel.getMessage());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void confirmImport() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.import_confirm_title)
                .setMessage(R.string.import_confirm_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.import_confirm_action, (dialog, which) ->
                        importLauncher.launch(IMPORT_MIME_TYPES))
                .show();
    }

    private void onExportTarget(@Nullable Uri destination) {
        if (destination != null) {
            viewModel.exportTo(destination);
        }
    }

    private void onImportSource(@Nullable Uri source) {
        if (source != null) {
            viewModel.importFrom(source);
        }
    }
}
