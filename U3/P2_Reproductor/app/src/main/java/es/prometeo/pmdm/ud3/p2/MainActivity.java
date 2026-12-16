
package es.prometeo.pmdm.ud3.p2;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p2.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P2";

    private static final String KEY_INDICE = "indice";
    private static final String KEY_POSICION = "posicion";
    private static final String KEY_REPRODUCIENDO = "reproduciendo";

    private enum Estado {
        INACTIVO, PREPARANDO, PREPARADO,
        REPRODUCIENDO, PAUSADO, COMPLETADO, ERROR
    }

    private ActivityMainBinding binding;

    private MediaPlayer player;
    private ObjectAnimator giro;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private Estado estado = Estado.INACTIVO;

    private final List<Pista> lista = new ArrayList<>();

    private int indiceActual = 0;
    private int posicionGuardada = 0;

    private boolean reproducirAlPreparar = false;
    private boolean restaurando = false;
    private boolean saltandoError = false;

    private int intentosError = 0;

    // Clase que representa cada canción
    private static class Pista {

        String titulo;
        int recurso;

        Pista(String titulo, int recurso) {
            this.titulo = titulo;
            this.recurso = recurso;
        }
    }

    // Actualización de la barra cada 200 ms
    private final Runnable actualizador = new Runnable() {

        @Override
        public void run() {

            if (player != null && estado == Estado.REPRODUCIENDO) {

                try {
                    int actual = player.getCurrentPosition();
                    int total = player.getDuration();

                    binding.seek.setProgress(actual);

                    binding.txtTiempo.setText(
                            tiempo(actual, total)
                    );

                } catch (IllegalStateException e) {
                    Log.e(TAG, "Error actualizando progreso", e);
                }
            }

            handler.postDelayed(this, 200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        inicializarLista();
        configurarDisco();
        configurarControles();

        if (savedInstanceState != null) {

            indiceActual = savedInstanceState.getInt(KEY_INDICE, 0);
            posicionGuardada = savedInstanceState.getInt(KEY_POSICION, 0);
            reproducirAlPreparar = savedInstanceState.getBoolean(
                    KEY_REPRODUCIENDO, false
            );

            restaurando = true;
        }

        indiceActual = Math.max(
                0,
                Math.min(indiceActual, lista.size() - 1)
        );

        prepararPista(reproducirAlPreparar);
    }

    // Crear las tres pistas de la lista
    private void inicializarLista() {

        lista.add(new Pista("Pista 1", R.raw.pista1));
        lista.add(new Pista("Pista 2", R.raw.pista2));
        lista.add(new Pista("Pista 3", R.raw.pista3));
    }

    // Configurar animación del disco
    private void configurarDisco() {

        giro = ObjectAnimator.ofFloat(
                binding.imgDisco,
                View.ROTATION,
                0f,
                360f
        );

        giro.setDuration(4000);
        giro.setRepeatCount(ValueAnimator.INFINITE);
        giro.setInterpolator(new LinearInterpolator());
    }

    // Configurar botones y barra de progreso
    private void configurarControles() {

        binding.btnPlayPausa.setOnClickListener(v -> {

            switch (estado) {

                case PREPARADO:
                case PAUSADO:
                    reproducir();
                    break;

                case COMPLETADO:
                    if (player != null) {
                        player.seekTo(0);
                        reproducir();
                    }
                    break;

                case REPRODUCIENDO:
                    pausar();
                    break;

                case PREPARANDO:
                    Toast.makeText(
                            this,
                            "Cargando pista...",
                            Toast.LENGTH_SHORT
                    ).show();
                    break;

                default:
                    Toast.makeText(
                            this,
                            "No se puede reproducir en este estado",
                            Toast.LENGTH_SHORT
                    ).show();
            }
        });

        binding.btnAnterior.setOnClickListener(v -> anterior());

        binding.btnSiguiente.setOnClickListener(v -> siguiente());

        // Botón para probar la pista dañada
        binding.btnPistaRota.setOnClickListener(v -> {
            reproducirAlPreparar = false;
            prepararRecurso(R.raw.pista_rota, "Pista dañada", false);
        });

        // Barra de progreso
        binding.seek.setOnSeekBarChangeListener(
                new android.widget.SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            android.widget.SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        if (fromUser && player != null
                                && (estado == Estado.REPRODUCIENDO
                                || estado == Estado.PAUSADO
                                || estado == Estado.PREPARADO)) {

                            try {
                                player.seekTo(progress);

                                binding.txtTiempo.setText(
                                        tiempo(progress, player.getDuration())
                                );

                            } catch (IllegalStateException e) {
                                Log.e(TAG, "No se pudo cambiar la posición", e);
                            }
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(
                            android.widget.SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            android.widget.SeekBar seekBar) {
                    }
                });
    }

    // Preparar la pista actual
    private void prepararPista(boolean reproducirAutomaticamente) {

        Pista pista = lista.get(indiceActual);

        binding.txtTitulo.setText(
                (indiceActual + 1) + "/" + lista.size()
                        + " · " + pista.titulo
        );

        prepararRecurso(
                pista.recurso,
                pista.titulo,
                reproducirAutomaticamente
        );
    }

    // Preparar un recurso de audio
    private void prepararRecurso(
            int recurso,
            String titulo,
            boolean reproducirAutomaticamente) {

        liberarPlayer();

        reproducirAlPreparar = reproducirAutomaticamente;

        Uri uri = Uri.parse(
                "android.resource://" + getPackageName() + "/" + recurso
        );

        player = new MediaPlayer();

        player.setAudioAttributes(
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
        );

        player.setOnPreparedListener(mp -> {

            setEstado(Estado.PREPARADO);

            binding.seek.setMax(mp.getDuration());
            binding.seek.setProgress(0);

            binding.txtTiempo.setText(
                    tiempo(0, mp.getDuration())
            );

            if (restaurando) {

                mp.seekTo(posicionGuardada);

                restaurando = false;
                posicionGuardada = 0;
            }

            intentosError = 0;

            if (reproducirAlPreparar) {
                reproducir();
            }

            reproducirAlPreparar = false;
        });

        // Al terminar una canción pasa automáticamente a la siguiente
        player.setOnCompletionListener(mp -> {

            setEstado(Estado.COMPLETADO);

            pausarDisco();

            siguienteAutomatico();
        });

        // Gestionar errores de reproducción
        player.setOnErrorListener((mp, what, extra) -> {

            Log.e(
                    TAG,
                    "Error en " + titulo
                            + " | what=" + what
                            + " | extra=" + extra
            );

            setEstado(Estado.ERROR);

            pausarDisco();

            liberarPlayer();

            Toast.makeText(
                    this,
                    "La pista " + titulo
                            + " está dañada. Saltando a la siguiente.",
                    Toast.LENGTH_LONG
            ).show();

            if (!saltandoError) {

                saltandoError = true;
                siguienteAutomatico();
                saltandoError = false;
            }

            return true;
        });

        try {

            player.setDataSource(this, uri);

            setEstado(Estado.PREPARANDO);

            player.prepareAsync();

        } catch (IOException | IllegalArgumentException e) {

            Log.e(TAG, "No se pudo abrir " + titulo, e);

            setEstado(Estado.ERROR);

            liberarPlayer();

            Toast.makeText(
                    this,
                    "No se pudo cargar " + titulo,
                    Toast.LENGTH_SHORT
            ).show();

            if (!saltandoError) {
                saltandoError = true;
                siguienteAutomatico();
                saltandoError = false;
            }
        }
    }

    // Reproducir
    private void reproducir() {

        if (player == null) return;

        try {

            player.start();

            setEstado(Estado.REPRODUCIENDO);

            binding.btnPlayPausa.setText(R.string.pausa);

            iniciarDisco();

        } catch (IllegalStateException e) {

            Log.e(TAG, "Error al reproducir", e);
        }
    }

    // Pausar
    private void pausar() {

        if (player == null) return;

        try {

            player.pause();

            setEstado(Estado.PAUSADO);

            binding.btnPlayPausa.setText(R.string.play);

            pausarDisco();

        } catch (IllegalStateException e) {

            Log.e(TAG, "Error al pausar", e);
        }
    }

    // Siguiente canción
    private void siguiente() {

        posicionGuardada = 0;
        restaurando = false;
        reproducirAlPreparar = false;

        indiceActual = (indiceActual + 1) % lista.size();

        prepararPista(false);
    }

    // Canción anterior
    private void anterior() {

        posicionGuardada = 0;
        restaurando = false;
        reproducirAlPreparar = false;

        indiceActual = (indiceActual - 1 + lista.size()) % lista.size();

        prepararPista(false);
    }

    // Siguiente canción al terminar o detectar un error
    private void siguienteAutomatico() {

        intentosError++;

        if (intentosError >= lista.size()) {

            Toast.makeText(
                    this,
                    "No hay pistas reproducibles",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        indiceActual = (indiceActual + 1) % lista.size();

        prepararPista(true);
    }

    // Iniciar animación del disco
    private void iniciarDisco() {

        if (giro.isStarted()) {
            giro.resume();
        } else {
            giro.start();
        }
    }

    // Pausar animación
    private void pausarDisco() {

        if (giro.isStarted() && giro.isRunning()) {
            giro.pause();
        }
    }

    // Liberar reproductor
    private void liberarPlayer() {

        if (player != null) {

            player.setOnPreparedListener(null);
            player.setOnCompletionListener(null);
            player.setOnErrorListener(null);

            player.release();
            player = null;
        }

        pausarDisco();
    }

    // Cambiar estado y registrar en Logcat
    private void setEstado(Estado nuevo) {

        estado = nuevo;

        binding.txtEstado.setText(
                getString(R.string.estado, nuevo.name())
        );

        Log.d(TAG, "Estado: " + nuevo);
    }

    // Formato mm:ss
    private static String mmss(int ms) {

        return String.format(
                Locale.getDefault(),
                "%d:%02d",
                ms / 60000,
                ms / 1000 % 60
        );
    }

    private static String tiempo(int actual, int total) {

        return mmss(actual) + " / " + mmss(total);
    }

    // Guardar posición y pista al girar
    @Override
    protected void onSaveInstanceState(Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putInt(KEY_INDICE, indiceActual);

        if (player != null) {

            try {
                posicionGuardada = player.getCurrentPosition();
            } catch (IllegalStateException e) {
                Log.e(TAG, "No se pudo guardar la posición", e);
            }
        }

        outState.putInt(KEY_POSICION, posicionGuardada);

        outState.putBoolean(
                KEY_REPRODUCIENDO,
                estado == Estado.REPRODUCIENDO
        );
    }

    @Override
    protected void onStart() {

        super.onStart();

        handler.post(actualizador);
    }

    @Override
    protected void onStop() {

        handler.removeCallbacks(actualizador);

        if (estado == Estado.REPRODUCIENDO) {
            pausar();
        }

        super.onStop();
    }

    @Override
    protected void onDestroy() {

        liberarPlayer();

        if (giro != null) {
            giro.cancel();
        }

        handler.removeCallbacks(actualizador);

        super.onDestroy();
    }
}