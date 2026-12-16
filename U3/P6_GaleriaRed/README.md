# Demo P6 · Galería en red con caché

Sesión 6 (22/12).

Cuadrícula de fotos descargadas con Glide: marcador, imagen de error, animación al tocar y un contador de **Red / Disco / Memoria** para ver la caché en acción.

## Qué remarcar

- Primera vez: todas vienen de **Red**. Recargar: de **Memoria**. «Sin memoria»: de **Disco**. «Sin caché»: otra vez de **Red**.
- La última URL no existe a propósito: aparece la imagen de error y el contador suma «Error».
- `contentDescription` en cada foto: el lector de pantalla (TalkBack) la lee.
- `GaleriaGlideModule` fija la caché (20 MB en memoria, 50 MB en disco); necesita `annotationProcessor(libs.glide.compiler)` en `app/build.gradle.kts`.
- Vaciar la caché de disco (`clearDiskCache()`) solo se puede hacer en segundo plano: por eso usa un `ExecutorService`.
- Las fotos de prueba vienen de Lorem Picsum (imágenes de Unsplash); se pueden cambiar por otras URL.

## Fuentes oficiales

- [Glide · documentación oficial](https://bumptech.github.io/glide/)
- [Glide · caché](https://bumptech.github.io/glide/doc/caching.html)
- [Android Developers · Gestión de mapas de bits y bibliotecas de carga](https://developer.android.com/topic/performance/graphics)
- [Android Developers · Hacer apps más accesibles](https://developer.android.com/guide/topics/ui/accessibility/apps)
- [Android Developers · Animación de propiedades](https://developer.android.com/develop/ui/views/animations/prop-animation)
