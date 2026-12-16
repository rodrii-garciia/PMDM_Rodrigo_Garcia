
package es.prometeo.pmdm.ud3.p1;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import es.prometeo.pmdm.ud3.p1.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P1";

    private ActivityMainBinding binding;

    // SoundPool
    private SoundPool soundPool;
    private int idBeep, idBoing, idTambor;
    private int efectosListos = 0;
    private float velocidad = 1.0f;

    // MediaPlayer
    private MediaPlayer musica;
    private int volumen = 100;
    private boolean silencio = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarControles();
    }

    private void configurarControles() {

        // Reproducción de efectos
        binding.btnBeep.setOnClickListener(v ->
                reproducirEfecto(idBeep));

        binding.btnBoing.setOnClickListener(v ->
                reproducirEfecto(idBoing));

        binding.btnTambor.setOnClickListener(v ->
                reproducirEfecto(idTambor));

        // Reproducción de música
        binding.btnPlay.setOnClickListener(v -> reproducirMusica());

        binding.btnPause.setOnClickListener(v -> {
            if (musica != null && musica.isPlaying()) {
                musica.pause();
                mostrarMusica("en pausa");
            }
        });

        binding.btnStop.setOnClickListener(v -> {
            liberarMusica();
            mostrarMusica("parada");
        });

        // Control de volumen (0-100)
        binding.seekVolumen.setMax(100);
        binding.seekVolumen.setProgress(100);

        binding.seekVolumen.setOnSeekBarChangeListener(
                new android.widget.SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            android.widget.SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        volumen = progress;

                        binding.txtVolumen.setText(
                                "Volumen: " + progress + "%"
                        );

                        actualizarVolumen();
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

        // Control de velocidad (0,5x - 2,0x)
        binding.seekVelocidad.setMax(150);
        binding.seekVelocidad.setProgress(50);

        binding.seekVelocidad.setOnSeekBarChangeListener(
                new android.widget.SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            android.widget.SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        velocidad = 0.5f + progress / 100f;

                        binding.txtVelocidad.setText(
                                String.format(
                                        java.util.Locale.getDefault(),
                                        "Velocidad: %.1fx",
                                        velocidad
                                )
                        );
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

        // Interruptor de silencio
        binding.switchSilencio.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    silencio = isChecked;
                    actualizarVolumen();
                });
    }

    // Crear los recursos al iniciar la actividad
    @Override
    protected void onStart() {
        super.onStart();

        crearSoundPool();
        Log.d(TAG, "onStart: recursos preparados");
    }

    private void crearSoundPool() {

        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(
                        AudioAttributes.CONTENT_TYPE_SONIFICATION
                )
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(atributos)
                .build();

        efectosListos = 0;

        soundPool.setOnLoadCompleteListener(
                (pool, sampleId, status) -> {

                    if (status == 0) {
                        efectosListos++;
                    }

                    binding.txtEfectos.setText(
                            getString(
                                    R.string.efectos_listos,
                                    efectosListos
                            )
                    );

                    Log.d(TAG, "Efecto cargado: " + sampleId);
                });

        idBeep = soundPool.load(this, R.raw.efecto_beep, 1);
        idBoing = soundPool.load(this, R.raw.efecto_boing, 1);
        idTambor = soundPool.load(this, R.raw.efecto_tambor, 1);
    }

    // Reproducir efectos con la velocidad seleccionada
    private void reproducirEfecto(int id) {

        if (soundPool == null || silencio || efectosListos < 3) {
            return;
        }

        soundPool.play(
                id,
                1f,
                1f,
                1,
                0,
                velocidad
        );
    }

    // Crear y reproducir música
    private void reproducirMusica() {

        if (musica == null) {

            musica = MediaPlayer.create(this, R.raw.pista2);

            if (musica == null) {
                mostrarMusica("error al cargar");
                return;
            }

            musica.setLooping(true);
        }

        if (silencio) {
            actualizarVolumen();
        }

        if (!musica.isPlaying()) {
            musica.start();
        }

        mostrarMusica("sonando");
    }

    // Actualizar volumen de la música
    private void actualizarVolumen() {

        if (musica != null) {

            float nivel = silencio ? 0f : volumen / 100f;

            musica.setVolume(nivel, nivel);
        }
    }

    private void mostrarMusica(String estado) {

        binding.txtMusica.setText(
                getString(R.string.musica_estado, estado)
        );

        Log.d(TAG, "Música: " + estado);
    }

    // Liberar MediaPlayer
    private void liberarMusica() {

        if (musica != null) {
            musica.release();
            musica = null;
        }
    }

    // Liberar todos los recursos al detener la actividad
    @Override
    protected void onStop() {

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }

        liberarMusica();

        Log.d(TAG, "onStop: recursos liberados");

        super.onStop();
    }
}