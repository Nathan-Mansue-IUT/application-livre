package fr.but.bibliotheque.ui.scan;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import fr.but.bibliotheque.R;
import fr.but.bibliotheque.databinding.FragmentScannerBinding;
import fr.but.bibliotheque.domain.isbn.IsbnValidator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Scans the ISBN barcode of a book with the camera (F05). The ISBN is validated by the user,
 * then sent back to the previous screen through its saved state.
 */
public class ScannerFragment extends Fragment {

    /** Key of the scanned ISBN in the saved state of the previous screen. */
    public static final String RESULT_ISBN = "scannedIsbn";

    private static final String TAG = "ScannerFragment";

    private FragmentScannerBinding binding;
    private ExecutorService analysisExecutor;
    private BarcodeScanner scanner;
    private ProcessCameraProvider cameraProvider;
    private boolean waitingForConfirmation;

    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    startCamera();
                } else {
                    showProblem(R.string.scan_permission_denied);
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentScannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        analysisExecutor = Executors.newSingleThreadExecutor();
        scanner = BarcodeScanning.getClient(new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13)
                .build());
        binding.retryButton.setOnClickListener(button -> requestCamera());
        requestCamera();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
        analysisExecutor.shutdown();
        scanner.close();
        binding = null;
    }

    private void requestCamera() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        binding.problemGroup.setVisibility(View.GONE);
        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(requireContext());
        future.addListener(() -> bindCamera(future),
                ContextCompat.getMainExecutor(requireContext()));
    }

    private void bindCamera(ListenableFuture<ProcessCameraProvider> future) {
        if (binding == null) {
            return;
        }
        try {
            cameraProvider = future.get();
            Preview preview = new Preview.Builder().build();
            preview.setSurfaceProvider(binding.preview.getSurfaceProvider());
            ImageAnalysis analysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build();
            analysis.setAnalyzer(analysisExecutor,
                    new IsbnBarcodeAnalyzer(scanner, new IsbnValidator(), this::onIsbnDetected));
            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(getViewLifecycleOwner(),
                    CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis);
        } catch (ExecutionException | IllegalArgumentException | IllegalStateException error) {
            Log.w(TAG, "Camera unavailable", error);
            showProblem(R.string.scan_camera_unavailable);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            showProblem(R.string.scan_camera_unavailable);
        }
    }

    /** The user validates the result before it is used ("aperçu et validation"). */
    private void onIsbnDetected(String isbn) {
        if (waitingForConfirmation || binding == null) {
            return;
        }
        waitingForConfirmation = true;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.scan_found_title)
                .setMessage(getString(R.string.scan_found_message, isbn))
                .setPositiveButton(R.string.scan_use, (dialog, which) -> deliver(isbn))
                .setNegativeButton(R.string.scan_retry, (dialog, which) ->
                        waitingForConfirmation = false)
                .setCancelable(false)
                .show();
    }

    private void deliver(String isbn) {
        NavController navController = NavHostFragment.findNavController(this);
        NavBackStackEntry previous = navController.getPreviousBackStackEntry();
        if (previous != null) {
            previous.getSavedStateHandle().set(RESULT_ISBN, isbn);
        }
        navController.popBackStack();
    }

    private void showProblem(int messageId) {
        if (binding != null) {
            binding.problemText.setText(messageId);
            binding.problemGroup.setVisibility(View.VISIBLE);
        }
    }
}
