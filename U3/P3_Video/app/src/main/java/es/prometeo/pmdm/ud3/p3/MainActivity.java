
package es.prometeo.pmdm.ud3.p3;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.ArrayList;
import java.util.List;

import es.prometeo.pmdm.ud3.p3.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P3";

    private static final String URL_RED =
            "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4";

    private static final String KEY_INDICE = "indice";
    private static final String KEY_POSICION = "posicion";
    private static final String KEY_REPRODUCIENDO = "reproduciendo";

    private ActivityMainBinding binding;
    private ExoPlayer player;

    private int indice = 0;
    private long posicion = 0L;
    private boolean reproducirAlVolver = true;
    private boolean hayError = false;

    private final List<MediaItem> lista = new ArrayList<>();

    private final Player.Listener escucha = new Player.Listener() {

        @Override
        public void onPlaybackStateChanged(int playbackState) {

            String nombre;

            switch (playbackState) {
                case Player.STATE_IDLE:
                    nombre = "Sin preparar";
                    break;

                case Player.STATE_BUFFERING:
                    nombre = "Cargando…";
                    break;

                case Player.STATE_READY:
                    nombre = "Listo";
                    break;

                case Player.STATE_ENDED:
                    nombre = "Terminado";
                    break;

                default:
                    nombre = "Desconocido";
            }

            binding.txtEstado.setText(
                    getString(R.string.estado, nombre)
            );

            Log.d(TAG, "Estado: " + nombre);
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {

            Log.d(TAG, "Reproduciendo: " + isPlaying);
        }

        @Override
        public void onMediaItemTransition(
                @Nullable MediaItem mediaItem,
                int reason) {

            if (mediaItem != null
                    && mediaItem.mediaMetadata.title != null) {

                binding.txtTitulo.setText(
                        mediaItem.mediaMetadata.title.toString()
                );
            }
        }

        @Override
        public void onPlayerError(
                @NonNull PlaybackException error) {

            hayError = true;

            String codigo = error.getErrorCodeName();
            String mensaje;

            switch (error.errorCode) {

                case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED:
                case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT:
                    mensaje = "No se puede conectar a Internet.";
                    break;

                case PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS:
                    mensaje = "El servidor no ha podido entregar el vídeo.";
                    break;

                case PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED:
                case PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED:
                    mensaje = "El formato del vídeo no es válido.";
                    break;

                default:
                    mensaje = "No se ha podido reproducir el vídeo.";
                    break;
            }

            binding.txtEstado.setText(
                    getString(R.string.error, mensaje + " (" + codigo + ")")
            );

            binding.btnReintentar.setVisibility(View.VISIBLE);

            Log.e(TAG, "Error de reproducción: " + codigo, error);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        crearLista();
        configurarControles();

        if (savedInstanceState != null) {

            indice = savedInstanceState.getInt(KEY_INDICE, 0);
            posicion = savedInstanceState.getLong(KEY_POSICION, 0L);

            reproducirAlVolver = savedInstanceState.getBoolean(
                    KEY_REPRODUCIENDO, true
            );
        }
    }

    // Crear los dos vídeos de la lista
    private void crearLista() {

        // Subtítulos del vídeo local
        Uri uriSubtitulos = Uri.parse(
                "android.resource://" + getPackageName()
                        + "/" + R.raw.subtitulos
        );

        MediaItem.SubtitleConfiguration subtitulos =
                new MediaItem.SubtitleConfiguration.Builder(uriSubtitulos)
                        .setMimeType(MimeTypes.TEXT_VTT)
                        .setLanguage("es")
                        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                        .build();

        // Vídeo local
        MediaItem local = new MediaItem.Builder()
                .setUri(
                        "android.resource://" + getPackageName()
                                + "/" + R.raw.video_prueba
                )
                .setMediaMetadata(
                        new MediaMetadata.Builder()
                                .setTitle("Vídeo local")
                                .build()
                )
                .setSubtitleConfigurations(
                        java.util.Collections.singletonList(subtitulos)
                )
                .build();

        // Vídeo en red
        MediaItem red = new MediaItem.Builder()
                .setUri(URL_RED)
                .setMediaMetadata(
                        new MediaMetadata.Builder()
                                .setTitle("Vídeo en red")
                                .build()
                )
                .build();

        lista.add(local);
        lista.add(red);
    }

    // Configurar botones
    private void configurarControles() {

        binding.btnAnterior.setOnClickListener(v -> anterior());

        binding.btnSiguiente.setOnClickListener(v -> siguiente());

        binding.btnReintentar.setOnClickListener(v -> reintentar());
    }

    // Crear el reproductor
    @Override
    protected void onStart() {

        super.onStart();

        iniciarReproductor();
    }

    private void iniciarReproductor() {

        player = new ExoPlayer.Builder(this).build();

        binding.playerView.setPlayer(player);

        player.addListener(escucha);

        indice = Math.max(0, Math.min(indice, lista.size() - 1));

        player.setMediaItems(lista, indice, posicion);

        player.setPlayWhenReady(reproducirAlVolver);

        player.prepare();

        binding.btnReintentar.setVisibility(View.GONE);
        hayError = false;
    }

    // Vídeo anterior
    private void anterior() {

        if (player == null) return;

        if (indice > 0) {
            player.seekToPreviousMediaItem();
        } else {
            player.seekTo(0, 0L);
        }

        binding.btnReintentar.setVisibility(View.GONE);
        hayError = false;
    }

    // Vídeo siguiente
    private void siguiente() {

        if (player == null) return;

        if (indice < lista.size() - 1) {
            player.seekToNextMediaItem();
        } else {
            player.seekTo(0, 0L);
        }

        binding.btnReintentar.setVisibility(View.GONE);
        hayError = false;
    }

    // Reintentar después de un error
    private void reintentar() {

        if (player == null) return;

        player.prepare();
        player.setPlayWhenReady(true);

        binding.btnReintentar.setVisibility(View.GONE);
        hayError = false;
    }

    // Guardar posición y liberar reproductor
    @Override
    protected void onStop() {

        liberarReproductor();

        super.onStop();
    }

    private void liberarReproductor() {

        if (player != null) {

            indice = player.getCurrentMediaItemIndex();

            if (indice < 0) {
                indice = 0;
            }

            posicion = player.getCurrentPosition();

            reproducirAlVolver = player.getPlayWhenReady();

            player.removeListener(escucha);

            player.release();

            player = null;
        }

        binding.playerView.setPlayer(null);
    }

    // Guardar estado al girar
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {

        if (player != null) {

            indice = player.getCurrentMediaItemIndex();

            if (indice < 0) {
                indice = 0;
            }

            posicion = player.getCurrentPosition();

            reproducirAlVolver = player.getPlayWhenReady();
        }

        outState.putInt(KEY_INDICE, indice);
        outState.putLong(KEY_POSICION, posicion);
        outState.putBoolean(KEY_REPRODUCIENDO, reproducirAlVolver);

        super.onSaveInstanceState(outState);
    }
}