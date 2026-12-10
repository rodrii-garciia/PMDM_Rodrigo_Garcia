package es.prometeo.pmdm.ud3.p4;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p4.databinding.ActivityMainBinding;

/**
 * Demo P4 · Captura con CameraX.
 * 1) Permiso de cámara en tiempo de ejecución.  2) Vista previa (Preview).
 * 3) Foto (ImageCapture) guardada en el almacenamiento propio de la app.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P4";

    private ActivityMainBinding binding;
    private ImageCapture imageCapture;

    // Contrato moderno para pedir un permiso: el resultado llega a esta lambda
    private final ActivityResultLauncher<String> pedirPermiso =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                Log.d(TAG, "Permiso de cámara concedido: " + concedido);
                if (concedido) iniciarCamara();
                else binding.txtEstado.setText(R.string.sin_permiso);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnFoto.setOnClickListener(v -> hacerFoto());

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            iniciarCamara();
        } else {
            pedirPermiso.launch(Manifest.permission.CAMERA);
        }
    }

    private void iniciarCamara() {
        ListenableFuture<ProcessCameraProvider> futuro = ProcessCameraProvider.getInstance(this);
        futuro.addListener(() -> {
            try {
                ProcessCameraProvider proveedor = futuro.get();

                // Caso de uso 1: lo que ve la cámara, en la PreviewView
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.viewFinder.getSurfaceProvider());

                // Caso de uso 2: hacer fotos
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                proveedor.unbindAll();
                // CameraX abre y cierra la cámara siguiendo el ciclo de vida de la actividad
                proveedor.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture);
                binding.txtEstado.setText(R.string.camara_lista);
            } catch (Exception e) {
                Log.e(TAG, "No se pudo abrir la cámara", e);
                binding.txtEstado.setText(R.string.camara_error);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void hacerFoto() {
        if (imageCapture == null) return;
        // Carpeta propia de la app: no necesita permiso de almacenamiento
        File carpeta = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        String nombre = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File archivo = new File(carpeta, "UD3_" + nombre + ".jpg");
        ImageCapture.OutputFileOptions opciones = new ImageCapture.OutputFileOptions.Builder(archivo).build();

        imageCapture.takePicture(opciones, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults resultado) {
                        long kb = archivo.length() / 1024;
                        binding.imgMiniatura.setImageURI(Uri.fromFile(archivo));
                        binding.txtEstado.setText(getString(R.string.foto_guardada, archivo.getName(), kb));
                        Log.d(TAG, "Foto en " + archivo.getAbsolutePath() + " (" + kb + " KB)");
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException e) {
                        Log.e(TAG, "Error al capturar (código " + e.getImageCaptureError() + ")", e);
                        Toast.makeText(MainActivity.this, R.string.foto_error, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
