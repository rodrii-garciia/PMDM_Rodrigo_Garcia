package es.prometeo.pmdm.ud3.p5;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.SystemClock;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import es.prometeo.pmdm.ud3.p5.databinding.ActivityMainBinding;

/**
 * Demo P5 · Procesar y convertir imágenes.
 * Cargar (recurso o selector de fotos) reduciendo tamaño, aplicar filtros con ColorMatrix,
 * rotar con Matrix y exportar a JPEG, PNG y WebP comparando tamaño y tiempo.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P5";

    // Cada fila calcula un canal (R, G, B, A) a partir de R, G, B, A y un desplazamiento
    private static final ColorMatrix SEPIA = new ColorMatrix(new float[]{
            0.393f, 0.769f, 0.189f, 0f, 0f,
            0.349f, 0.686f, 0.168f, 0f, 0f,
            0.272f, 0.534f, 0.131f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f});
    private static final ColorMatrix INVERTIR = new ColorMatrix(new float[]{
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f});

    private ActivityMainBinding binding;
    private Bitmap original;
    private Bitmap actual;

    // Selector de fotos del sistema: no necesita ningún permiso de almacenamiento
    private final ActivityResultLauncher<PickVisualMediaRequest> elegirFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) cargarDesdeUri(uri); else Log.d(TAG, "No se eligió ninguna foto");
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Imagen de ejemplo incluida en res/drawable-nodpi (no se escala por densidad)
        mostrarNueva(BitmapFactory.decodeResource(getResources(), R.drawable.paisaje));

        binding.btnElegir.setOnClickListener(v -> elegirFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        binding.btnOriginal.setOnClickListener(v -> mostrar(original));
        binding.btnGris.setOnClickListener(v -> {
            ColorMatrix gris = new ColorMatrix();
            gris.setSaturation(0f);
            mostrar(filtro(actual, gris));
        });
        binding.btnSepia.setOnClickListener(v -> mostrar(filtro(actual, SEPIA)));
        binding.btnInvertir.setOnClickListener(v -> mostrar(filtro(actual, INVERTIR)));
        binding.btnRotar.setOnClickListener(v -> mostrar(rotar(actual, 90f)));
        binding.btnExportar.setOnClickListener(v -> exportar(actual));
    }

    // ---- 1. Cargar sin agotar la memoria: primero se mide, luego se decodifica reducida ----
    private void cargarDesdeUri(Uri uri) {
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, opciones);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo leer la foto", e);
            return;
        }
        Log.d(TAG, "Original: " + opciones.outWidth + "x" + opciones.outHeight + " " + opciones.outMimeType);

        opciones.inSampleSize = muestreo(opciones.outWidth, opciones.outHeight, 1080);
        opciones.inJustDecodeBounds = false;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(in, null, opciones);
            if (bmp != null) mostrarNueva(bmp);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo decodificar la foto", e);
        }
    }

    /** Potencia de 2 que deja el lado mayor por debajo de max píxeles. */
    private static int muestreo(int ancho, int alto, int max) {
        int n = 1;
        while (Math.max(ancho, alto) / (n * 2) >= max) n *= 2;
        return n;
    }

    // ---- 2. Procesar: filtros de color y transformaciones ----
    private static Bitmap filtro(Bitmap src, ColorMatrix matriz) {
        Bitmap salida = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
        Paint pincel = new Paint();
        pincel.setColorFilter(new ColorMatrixColorFilter(matriz));
        new Canvas(salida).drawBitmap(src, 0f, 0f, pincel);
        return salida;
    }

    private static Bitmap rotar(Bitmap src, float grados) {
        Matrix m = new Matrix();
        m.postRotate(grados);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
    }

    // ---- 3. Convertir de formato: el mismo bitmap codificado de tres formas ----
    @SuppressWarnings("deprecation")
    private void exportar(Bitmap bmp) {
        Bitmap.CompressFormat webp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        Bitmap.CompressFormat[] formatos = {Bitmap.CompressFormat.JPEG, Bitmap.CompressFormat.PNG, webp};
        String[] extensiones = {"jpg", "png", "webp"};
        int[] calidades = {80, 100, 80};               // PNG no tiene pérdida: ignora la calidad

        File carpeta = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        StringBuilder informe = new StringBuilder("Exportado " + bmp.getWidth() + "x" + bmp.getHeight() + ":\n");
        for (int i = 0; i < formatos.length; i++) {
            File archivo = new File(carpeta, "export." + extensiones[i]);
            long t0 = SystemClock.elapsedRealtime();
            try (FileOutputStream out = new FileOutputStream(archivo)) {
                bmp.compress(formatos[i], calidades[i], out);
            } catch (IOException e) {
                Log.e(TAG, "No se pudo exportar " + extensiones[i], e);
                continue;
            }
            long ms = SystemClock.elapsedRealtime() - t0;
            informe.append("· ").append(extensiones[i].toUpperCase()).append(": ")
                    .append(archivo.length() / 1024).append(" KB en ").append(ms).append(" ms\n");
        }
        binding.txtInfo.setText(informe.toString().trim());
        Log.d(TAG, informe.toString());
    }

    private void mostrarNueva(Bitmap bmp) {
        original = bmp;
        mostrar(bmp);
    }

    private void mostrar(Bitmap bmp) {
        actual = bmp;
        binding.img.setImageBitmap(bmp);
        binding.txtInfo.setText(getString(R.string.info, bmp.getWidth(), bmp.getHeight(), bmp.getByteCount() / 1024));
    }
}
