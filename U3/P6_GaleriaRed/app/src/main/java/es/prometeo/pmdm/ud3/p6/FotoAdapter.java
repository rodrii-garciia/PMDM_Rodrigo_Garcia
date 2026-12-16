package es.prometeo.pmdm.ud3.p6;

import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import java.util.List;
import java.util.function.Consumer;

import es.prometeo.pmdm.ud3.p6.databinding.ItemFotoBinding;

/** Adaptador de la cuadrícula: cada celda descarga su foto con Glide y avisa de dónde vino. */
public class FotoAdapter extends RecyclerView.Adapter<FotoAdapter.Celda> {

    static class Celda extends RecyclerView.ViewHolder {
        final ItemFotoBinding binding;
        Celda(ItemFotoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private final List<Foto> fotos;
    private final Consumer<String> alCargar;

    public FotoAdapter(List<Foto> fotos, Consumer<String> alCargar) {
        this.fotos = fotos;
        this.alCargar = alCargar;
    }

    @NonNull
    @Override
    public Celda onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Celda(ItemFotoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public int getItemCount() {
        return fotos.size();
    }

    @Override
    public void onBindViewHolder(@NonNull Celda celda, int position) {
        Foto foto = fotos.get(position);

        // Accesibilidad: el lector de pantalla leerá esta descripción
        celda.binding.img.setContentDescription(foto.descripcion);

        Glide.with(celda.binding.img)
                .load(foto.url)
                .placeholder(R.drawable.ic_cargando)   // mientras descarga
                .error(R.drawable.ic_error)            // si falla (404, sin red…)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onResourceReady(@NonNull Drawable recurso, @NonNull Object modelo,
                                                   Target<Drawable> destino, @NonNull DataSource origen,
                                                   boolean primeraVez) {
                        String texto;
                        switch (origen) {
                            case MEMORY_CACHE: texto = "Memoria"; break;
                            case DATA_DISK_CACHE:
                            case RESOURCE_DISK_CACHE: texto = "Disco"; break;
                            case REMOTE: texto = "Red"; break;
                            default: texto = "Local";
                        }
                        celda.binding.txtOrigen.setText(texto);
                        alCargar.accept(texto);
                        return false;   // false: Glide coloca la imagen en el ImageView
                    }

                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, @Nullable Object modelo,
                                                @NonNull Target<Drawable> destino, boolean primeraVez) {
                        Log.e("P6", "No se pudo cargar " + foto.url, e);
                        celda.binding.txtOrigen.setText("Error");
                        alCargar.accept("Error");
                        return false;   // false: Glide muestra la imagen de error
                    }
                })
                .into(celda.binding.img);

        // Animación al tocar: pequeño "latido" con ViewPropertyAnimator
        celda.binding.img.setOnClickListener(v -> v.animate().scaleX(1.08f).scaleY(1.08f).setDuration(120)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(120).start())
                .start());
    }
}
