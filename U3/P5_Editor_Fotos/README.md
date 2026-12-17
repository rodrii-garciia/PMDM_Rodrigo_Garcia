# E5 · Editor de fotos

## Descripción

Aplicación Android desarrollada en Java para seleccionar fotografías, cargarlas de forma reducida, aplicar filtros y ajustes de imagen, comparar formatos de exportación y guardar el resultado en la galería.

## Nivel 1 · Selección y carga reducida

- Selección de imágenes mediante el Photo Picker del sistema.
- Decodificación en dos fases con `BitmapFactory.Options`: primero se consultan las dimensiones y después se carga la imagen con `inSampleSize`.
- Se limita el lado mayor de la imagen cargada a menos de 1080 píxeles.
- El valor de `inSampleSize` y las dimensiones originales se registran en Logcat con la etiqueta `P5`.
- Interruptor para activar o desactivar la escala de grises.

## Nivel 2 · Edición de imagen

- Ajustes de brillo y contraste mediante dos `SeekBar`.
- Aplicación de transformaciones de color con `ColorMatrix` y `ColorMatrixColorFilter`.
- Filtros adicionales: sepia e inversión de colores.
- Rotación de la imagen en incrementos de 90 grados mediante `Matrix`.

## Reto · Comparación y guardado

- Control de calidad de exportación entre el 5 % y el 100 %.
- Comparación de JPEG, PNG y WebP mostrando tamaño en KB y tiempo de codificación en milisegundos.
- Guardado de la imagen editada en formato WebP en la galería, dentro de `Pictures/UD3`, mediante `MediaStore`.
- La aplicación muestra el nombre y tamaño del archivo guardado.

## Formatos

| Formato | Características |
|---|---|
| JPEG | Compresión con pérdida; adecuado para fotografías. |
| PNG | Compresión sin pérdida; conserva transparencia. |
| WebP | Formato moderno con buena compresión; se utiliza para guardar la imagen editada. |

## Permisos

La selección utiliza el Photo Picker del sistema, por lo que no se solicita acceso general al almacenamiento. En Android 10 o superior, `MediaStore` permite guardar en `Pictures/UD3` sin solicitar permiso de almacenamiento..
