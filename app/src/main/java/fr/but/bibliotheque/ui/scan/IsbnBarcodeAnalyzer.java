package fr.but.bibliotheque.ui.scan;

import android.media.Image;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import fr.but.bibliotheque.domain.isbn.IsbnValidator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Reads the camera frames with ML Kit and reports the first valid ISBN barcode. */
public class IsbnBarcodeAnalyzer implements ImageAnalysis.Analyzer {

    private static final String TAG = "IsbnBarcodeAnalyzer";

    private final BarcodeScanner scanner;
    private final IsbnValidator isbnValidator;
    private final Consumer<String> onIsbnFound;

    /**
     * Creates the analyzer.
     *
     * @param scanner the ML Kit barcode scanner
     * @param isbnValidator keeps only valid ISBN codes
     * @param onIsbnFound receives each valid ISBN, on the main thread
     */
    public IsbnBarcodeAnalyzer(BarcodeScanner scanner, IsbnValidator isbnValidator,
            Consumer<String> onIsbnFound) {
        this.scanner = scanner;
        this.isbnValidator = isbnValidator;
        this.onIsbnFound = onIsbnFound;
    }

    @Override
    @OptIn(markerClass = ExperimentalGetImage.class)
    public void analyze(@NonNull ImageProxy imageProxy) {
        Image mediaImage = imageProxy.getImage();
        if (mediaImage == null) {
            imageProxy.close();
            return;
        }
        InputImage image = InputImage.fromMediaImage(mediaImage,
                imageProxy.getImageInfo().getRotationDegrees());
        scanner.process(image)
                .addOnSuccessListener(this::reportIsbn)
                .addOnFailureListener(error -> Log.w(TAG, "Barcode analysis failed", error))
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void reportIsbn(List<Barcode> barcodes) {
        for (Barcode barcode : barcodes) {
            Optional<String> isbn = isbnValidator.normalize(barcode.getRawValue());
            if (isbn.isPresent()) {
                onIsbnFound.accept(isbn.get());
                return;
            }
        }
    }
}
