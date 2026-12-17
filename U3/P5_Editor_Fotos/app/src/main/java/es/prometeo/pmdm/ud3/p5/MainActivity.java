package es.prometeo.pmdm.ud3.p5;

import android.content.ContentValues;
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
import android.provider.MediaStore;
import android.util.Log;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import es.prometeo.pmdm.ud3.p5.databinding.ActivityMainBinding;

/**
 * Editor de imágenes E5. Selecciona fotografías, las decodifica reducidas,
 * aplica filtros con ColorMatrix, transforma con Matrix y exporta mediante MediaStore.
 * Criterios trabajados: CE c y d.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P5";
    private static final int MAX_LADO = 1080;

    private ActivityMainBinding binding;
    private Bitmap original;
    private Bitmap actual;
    private boolean actualizandoControles;

    private final ActivityResultLauncher<PickVisualMediaRequest> elegirFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) cargarDesdeUri(uri);
                else Log.d(TAG, "Selección cancelada");
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mostrarNueva(BitmapFactory.decodeResource(getResources(), R.drawable.paisaje));

        binding.btnElegir.setOnClickListener(v -> elegirFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()));
        binding.btnOriginal.setOnClickListener(v -> {
            reiniciarAjustes();
            mostrar(original);
        });
        binding.switchGris.setOnCheckedChangeListener((button, activado) -> {
            if (activado) aplicarFiltroGris();
            else mostrar(original);
        });
        binding.btnSepia.setOnClickListener(v -> aplicarMatriz(new ColorMatrix(new float[]{
                .393f,.769f,.189f,0,0, .349f,.686f,.168f,0,0,
                .272f,.534f,.131f,0,0, 0,0,0,1,0})));
        binding.btnInvertir.setOnClickListener(v -> aplicarMatriz(new ColorMatrix(new float[]{
                -1,0,0,0,255, 0,-1,0,0,255, 0,0,-1,0,255, 0,0,0,1,0})));
        binding.btnRotar.setOnClickListener(v -> {
            if (actual != null) mostrar(rotar(actual, 90f));
        });
        binding.btnComparar.setOnClickListener(v -> compararFormatos());
        binding.btnGuardar.setOnClickListener(v -> guardarWebpEnGaleria());

        SeekBar.OnSeekBarChangeListener ajustesListener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !actualizandoControles) aplicarAjustes();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        };
        binding.seekBrillo.setOnSeekBarChangeListener(ajustesListener);
        binding.seekContraste.setOnSeekBarChangeListener(ajustesListener);
        binding.seekCalidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                binding.txtCalidad.setText("Calidad de exportación: " + (progress + 5) + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        binding.seekCalidad.setProgress(75);
    }

    private void cargarDesdeUri(Uri uri) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo leer la imagen", e);
            informarError("No se pudo abrir la imagen.");
            return;
        }
        int sample = muestreo(bounds.outWidth, bounds.outHeight, MAX_LADO);
        Log.d(TAG, "Imagen original: " + bounds.outWidth + "x" + bounds.outHeight
                + " | inSampleSize=" + sample);
        bounds.inJustDecodeBounds = false;
        bounds.inSampleSize = sample;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(in, null, bounds);
            if (bmp != null) mostrarNueva(bmp);
            else informarError("No se pudo decodificar la imagen.");
        } catch (IOException e) {
            Log.e(TAG, "Error decodificando imagen", e);
            informarError("Error al cargar la imagen.");
        }
    }

    /** Calcula una potencia de dos para mantener el lado mayor por debajo de 1080 px. */
    private static int muestreo(int ancho, int alto, int max) {
        int sample = 1;
        while (Math.max(ancho, alto) / (sample * 2) >= max) sample *= 2;
        return sample;
    }

    private void aplicarFiltroGris() {
        ColorMatrix gris = new ColorMatrix();
        gris.setSaturation(0f);
        aplicarMatriz(gris);
    }

    private void aplicarMatriz(ColorMatrix matriz) {
        if (actual == null) return;
        Bitmap salida = Bitmap.createBitmap(actual.getWidth(), actual.getHeight(), Bitmap.Config.ARGB_8888);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(matriz));
        new Canvas(salida).drawBitmap(actual, 0, 0, paint);
        mostrar(salida);
    }

    private void aplicarAjustes() {
        if (original == null) return;
        float brillo = binding.seekBrillo.getProgress() - 100f;
        float contraste = binding.seekContraste.getProgress() / 100f;
        float translate = 128f * (1f - contraste) + brillo;
        ColorMatrix matriz = new ColorMatrix(new float[]{
                contraste,0,0,0,translate,
                0,contraste,0,0,translate,
                0,0,contraste,0,translate,
                0,0,0,1,0});
        Bitmap salida = Bitmap.createBitmap(original.getWidth(), original.getHeight(), Bitmap.Config.ARGB_8888);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(matriz));
        new Canvas(salida).drawBitmap(original, 0, 0, paint);
        actual = salida;
        binding.img.setImageBitmap(actual);
        binding.txtInfo.setText("Brillo: " + (int) brillo + " · Contraste: " + String.format(java.util.Locale.US, "%.1f", contraste));
    }

    private static Bitmap rotar(Bitmap src, float grados) {
        Matrix matrix = new Matrix();
        matrix.postRotate(grados);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), matrix, true);
    }

    private void compararFormatos() {
        if (actual == null) return;
        int calidad = binding.seekCalidad.getProgress() + 5;
        Bitmap.CompressFormat webp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        Bitmap.CompressFormat[] formatos = {Bitmap.CompressFormat.JPEG, Bitmap.CompressFormat.PNG, webp};
        String[] nombres = {"JPEG", "PNG", "WebP"};
        String[] extensiones = {"jpg", "png", "webp"};
        StringBuilder resultado = new StringBuilder("Comparación (calidad " + calidad + "%):\n");
        File carpeta = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (carpeta == null || (!carpeta.exists() && !carpeta.mkdirs())) {
            informarError("No se pudo acceder al almacenamiento.");
            return;
        }
        for (int i = 0; i < formatos.length; i++) {
            File archivo = new File(carpeta, "comparacion." + extensiones[i]);
            long inicio = SystemClock.elapsedRealtime();
            try (FileOutputStream out = new FileOutputStream(archivo)) {
                actual.compress(formatos[i], i == 1 ? 100 : calidad, out);
            } catch (IOException e) {
                Log.e(TAG, "Error exportando " + nombres[i], e);
                continue;
            }
            long ms = SystemClock.elapsedRealtime() - inicio;
            long kb = Math.max(1, archivo.length() / 1024);
            resultado.append(nombres[i]).append(": ").append(kb).append(" KB · ").append(ms).append(" ms\n");
            Log.d(TAG, nombres[i] + " | " + kb + " KB | " + ms + " ms | calidad=" + calidad);
        }
        binding.txtInfo.setText(resultado.toString().trim());
    }

    private void guardarWebpEnGaleria() {
        if (actual == null) return;
        String nombre = "diario_" + System.currentTimeMillis() + ".webp";
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, nombre);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/webp");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/UD3");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
        }
        Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            informarError("No se pudo crear el archivo en la galería.");
            return;
        }
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        if (!actual.compress(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP, 90, buffer)) {
            getContentResolver().delete(uri, null, null);
            informarError("No se pudo codificar WebP.");
            return;
        }
        byte[] datos = buffer.toByteArray();
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IOException("No se pudo abrir el destino");
            out.write(datos);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues finalValues = new ContentValues();
                finalValues.put(MediaStore.Images.Media.IS_PENDING, 0);
                getContentResolver().update(uri, finalValues, null, null);
            }
            binding.txtInfo.setText("Guardada en Pictures/UD3\n" + nombre + " · "
                    + Math.max(1, datos.length / 1024) + " KB");
            Toast.makeText(this, "Imagen guardada en la galería", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Imagen guardada en MediaStore: " + uri);
        } catch (IOException e) {
            getContentResolver().delete(uri, null, null);
            Log.e(TAG, "Error guardando WebP", e);
            informarError("No se pudo guardar la imagen.");
        }
    }

    private void mostrarNueva(Bitmap bmp) {
        original = bmp;
        reiniciarAjustes();
        mostrar(bmp);
    }

    private void reiniciarAjustes() {
        actualizandoControles = true;
        binding.seekBrillo.setProgress(100);
        binding.seekContraste.setProgress(100);
        actualizandoControles = false;
    }

    private void mostrar(Bitmap bmp) {
        if (bmp == null) return;
        actual = bmp;
        binding.img.setImageBitmap(bmp);
        binding.txtInfo.setText(bmp.getWidth() + " x " + bmp.getHeight() + " px · "
                + (bmp.getByteCount() / 1024) + " KB en memoria");
    }

    private void informarError(String mensaje) {
        binding.txtInfo.setText(mensaje);
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }
}
