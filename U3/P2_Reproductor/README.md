# E2 — Lista de reproducción

## Descripción
Aplicación Android desarrollada en Java que permite reproducir una lista de canciones utilizando MediaPlayer.

## Nivel 1 — Barra de progreso y tiempo
- Barra de progreso sincronizada con la reproducción.
- Posibilidad de cambiar la posición mediante SeekBar.
- Tiempo transcurrido y duración total en formato mm:ss.

## Nivel 2 — Lista de reproducción
- Lista circular de tres canciones.
- Botones Anterior y Siguiente.
- Indicador de posición y título de la canción.
- Reproducción automática de la siguiente pista al terminar.

## Reto — Gestión de errores y animaciones
- Detección de errores mediante setOnErrorListener().
- Aviso y salto automático de pistas dañadas.
- Disco animado mientras se reproduce música.
- Conservación de la pista y posición al girar la pantalla.

## Pregunta teórica

**¿Qué pasa si onError() devuelve false?**

Indica que el error no ha sido gestionado por nuestra aplicación. Android puede aplicar su tratamiento predeterminado del error. Si devuelve true, indicamos que hemos gestionado el error nosotros mismos.

## Capturas
- [Añadir captura del reproductor]
- [Añadir captura de Logcat]

## Pruebas
- Reproducción de las tres canciones.
- Navegación circular.
- Reproducción automática.
- Prueba de pista dañada.
- Rotación de pantalla.
