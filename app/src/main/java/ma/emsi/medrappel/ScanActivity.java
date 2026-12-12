/*
 * Projet       : MedRappel
 * Fichier      : ScanActivity.java
 * Description  : Scan reel du code-barres avec CameraX et ML Kit
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.concurrent.Executor;

public class ScanActivity extends AppCompatActivity {

    public static final String EXTRA_CODE_BARRES = "extra_code_barres";

    private BarcodeScanner scanner;
    private boolean termine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        findViewById(R.id.btnFermerScan).setOnClickListener(v -> finish());
        demarrerCamera();
    }

    private void demarrerCamera() {
        Executor mainExecutor = ContextCompat.getMainExecutor(this);
        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                PreviewView previewView = findViewById(R.id.previewCamera);

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                scanner = BarcodeScanning.getClient(
                        new BarcodeScannerOptions.Builder()
                                .setBarcodeFormats(
                                        Barcode.FORMAT_CODE_128,
                                        Barcode.FORMAT_EAN_13,
                                        Barcode.FORMAT_EAN_8,
                                        Barcode.FORMAT_UPC_A,
                                        Barcode.FORMAT_QR_CODE,
                                        Barcode.FORMAT_CODE_39)
                                .build());

                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                analysis.setAnalyzer(mainExecutor, this::analyserImage);

                CameraSelector selector = CameraSelector.DEFAULT_BACK_CAMERA;
                provider.unbindAll();
                provider.bindToLifecycle(this, selector, preview, analysis);
            } catch (Exception e) {
                Toast.makeText(this, R.string.scan_permission_refusee, Toast.LENGTH_SHORT).show();
                finish();
            }
        }, mainExecutor);
    }

    @SuppressLint("UnsafeOptInUsageError")
    private void analyserImage(ImageProxy imageProxy) {
        if (scanner == null || imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }
        InputImage image = InputImage.fromMediaImage(
                imageProxy.getImage(), imageProxy.getImageInfo().getRotationDegrees());
        scanner.process(image)
                .addOnSuccessListener(barcodes -> {
                    if (!barcodes.isEmpty()) {
                        String code = barcodes.get(0).getRawValue();
                        if (code != null && !code.isEmpty()) {
                            renvoyerCode(code.trim());
                        }
                    }
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void renvoyerCode(String code) {
        if (termine) {
            return;
        }
        termine = true;
        Intent resultat = new Intent();
        resultat.putExtra(EXTRA_CODE_BARRES, code);
        setResult(RESULT_OK, resultat);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (scanner != null) {
            scanner.close();
            scanner = null;
        }
        super.onDestroy();
    }
}
