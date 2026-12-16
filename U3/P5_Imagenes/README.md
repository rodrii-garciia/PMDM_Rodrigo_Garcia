# Demo P5 · Procesar y convertir imágenes

Sesión 5 (18/12).

Carga reducida (`inSampleSize`), filtros con `ColorMatrix` (gris, sepia, invertir), rotación con `Matrix` y exportación a JPEG, PNG y WebP comparando tamaño y tiempo.

## Qué remarcar

- Una foto de 12 MP ocupa unos 48 MB en memoria (4 bytes por píxel): por eso se reduce al cargar.
- El selector de fotos del sistema no necesita permisos.
- PNG no tiene pérdida (ignora la calidad); JPEG y WebP sí: a menor calidad, menos KB.
- La imagen `paisaje.jpg` se ha generado para este material y es de uso libre.

## Fuentes oficiales

- [Android Developers · Cargar mapas de bits grandes de forma eficiente](https://developer.android.com/topic/performance/graphics/load-bitmap)
- [Android Developers · Selector de fotos (Photo Picker)](https://developer.android.com/training/data-storage/shared/photopicker)
- [Android Developers · ColorMatrix (referencia)](https://developer.android.com/reference/android/graphics/ColorMatrix)
- [Android Developers · Bitmap.CompressFormat (referencia)](https://developer.android.com/reference/android/graphics/Bitmap.CompressFormat)
- [Android Developers · Formatos multimedia admitidos](https://developer.android.com/media/platform/supported-formats)
