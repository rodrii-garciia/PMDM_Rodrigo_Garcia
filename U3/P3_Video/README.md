# E3 · Reproductor de vídeo

## Descripción

Aplicación Android desarrollada en Java que permite reproducir vídeos locales y vídeos alojados en Internet mediante **Media3 ExoPlayer**.

La interfaz utiliza `PlayerView` para mostrar el vídeo y sus controles, además de mostrar el título del contenido y el estado actual del reproductor.

## Nivel 1 · Vídeo local

- Reproducción automática del vídeo `video_prueba.mp4` almacenado en `res/raw`.
- Creación de la URI del recurso mediante el esquema `android.resource://`.
- Integración de ExoPlayer con `PlayerView`.

## Nivel 2 · Lista, estado y botones

- Lista de reproducción con dos vídeos:
    - Vídeo local: `video_prueba.mp4`.
    - Vídeo en línea: Big Buck Bunny.
- Botones **Anterior** y **Siguiente** para cambiar de vídeo.
- Visualización del título del vídeo actual.
- Información del estado del reproductor en español:
    - Cargando…
    - Listo
    - Terminado

## Reto · Subtítulos, errores y ciclo de vida

- Incorporación de subtítulos mediante el archivo `subtitulos.vtt`, asociado al vídeo local.
- Configuración del formato `MimeTypes.TEXT_VTT` y del idioma español (`es`).
- Gestión de errores de reproducción mediante mensajes comprensibles.
- Botón **Reintentar** para volver a preparar el reproductor después de un error.
- Conservación del vídeo actual y de su posición al girar la pantalla.
- Creación del reproductor en `onStart()` y liberación en `onStop()`.

## Secuencia de estados del reproductor

Durante la reproducción normal, ExoPlayer puede pasar por los siguientes estados:

| Estado interno | Significado |
|---|---|
| `IDLE` | Reproductor sin preparar o después de un error. |
| `BUFFERING` | Cargando el contenido o almacenando datos. |
| `READY` | Contenido preparado y listo para reproducirse. |
| `ENDED` | Reproducción finalizada. |

Secuencia habitual al reproducir un vídeo:

`IDLE → BUFFERING → READY → ENDED`

Al producirse un error, el reproductor vuelve a `IDLE`. Al pulsar **Reintentar**, se ejecuta `prepare()` para intentar iniciar de nuevo la reproducción.