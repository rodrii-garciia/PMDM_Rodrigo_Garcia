package es.prometeo.pmdm.ud3.p6;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.load.engine.cache.InternalCacheDiskCacheFactory;
import com.bumptech.glide.load.engine.cache.LruResourceCache;
import com.bumptech.glide.module.AppGlideModule;

/**
 * Configura UNA vez el cargador de imágenes de toda la app (Glide).
 * Dos niveles de caché: memoria (rapidísima, se pierde al cerrar) y disco (sobrevive).
 */
@GlideModule
public final class GaleriaGlideModule extends AppGlideModule {

    @Override
    public void applyOptions(@NonNull Context context, @NonNull GlideBuilder builder) {
        builder.setMemoryCache(new LruResourceCache(20L * 1024 * 1024));                       // 20 MB en memoria
        builder.setDiskCache(new InternalCacheDiskCacheFactory(context, "imagenes", 50L * 1024 * 1024)); // 50 MB en disco
        builder.setLogLevel(Log.DEBUG);                                                         // trazas de Glide en Logcat
    }

    @Override
    public boolean isManifestParsingEnabled() {
        return false;   // módulo moderno: no busca configuraciones antiguas en el manifiesto
    }
}
