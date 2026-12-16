package es.prometeo.pmdm.ud3.p6;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.prometeo.pmdm.ud3.p6.databinding.ActivityMainBinding;

/**
 * Demo P6 · Multimedia en red con caché.
 * Una cuadrícula de fotos descargadas con Glide: marcador mientras carga, imagen de error,
 * animación al tocar y un contador que dice de dónde vino cada imagen (red, disco o memoria).
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P6";

    private ActivityMainBinding binding;
    private FotoAdapter adaptador;
    private final Map<String, Integer> cuenta = new LinkedHashMap<>();
    private final ExecutorService segundoPlano = Executors.newSingleThreadExecutor();

    /** Imágenes de prueba (Lorem Picsum, fotos de Unsplash con licencia libre). La última URL no existe a propósito. */
    private static List<Foto> fotos() {
        List<Foto> lista = new ArrayList<>();
        for (int id = 10; id <= 16; id++) {
            lista.add(new Foto("https://picsum.photos/id/" + id + "/600/400", "Foto de paisaje número " + id));
        }
        lista.add(new Foto("https://picsum.photos/id/esta-no-existe/600/400", "Imagen que no existe (prueba de error)"));
        return lista;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adaptador = new FotoAdapter(fotos(), this::contar);
        binding.lista.setLayoutManager(new GridLayoutManager(this, 2));
        binding.lista.setAdapter(adaptador);

        binding.btnRecargar.setOnClickListener(v -> recargar());
        binding.btnVaciarMemoria.setOnClickListener(v -> {
            Glide.get(this).clearMemory();            // la próxima carga vendrá del DISCO
            recargar();
        });
        binding.btnVaciarTodo.setOnClickListener(v -> {
            Glide.get(this).clearMemory();
            // El disco solo se puede vaciar en segundo plano; al terminar, se recarga en el hilo principal
            segundoPlano.execute(() -> {
                Glide.get(this).clearDiskCache();     // la próxima carga vendrá de la RED
                runOnUiThread(this::recargar);
            });
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void recargar() {
        cuenta.clear();
        binding.txtCuenta.setText(R.string.cuenta_inicial);
        adaptador.notifyDataSetChanged();
    }

    private void contar(String origen) {
        Integer n = cuenta.get(origen);
        cuenta.put(origen, n == null ? 1 : n + 1);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : cuenta.entrySet()) {
            if (sb.length() > 0) sb.append("  ·  ");
            sb.append(e.getKey()).append(": ").append(e.getValue());
        }
        binding.txtCuenta.setText(sb.toString());
        Log.d(TAG, "Cuenta › " + cuenta);
    }

    @Override
    protected void onDestroy() {
        segundoPlano.shutdown();
        super.onDestroy();
    }
}
