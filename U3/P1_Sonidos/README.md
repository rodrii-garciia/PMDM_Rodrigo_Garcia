# E1 — Botonera de sonidos

## Descripción
Aplicación Android desarrollada en Java que permite reproducir efectos de sonido simultáneos y música de fondo mediante SoundPool y MediaPlayer.

## Nivel 1 — Tres efectos
- Tres botones: Beep, Boing y Tambor.
- Reproducción mediante un único objeto SoundPool.
- Los efectos pueden reproducirse simultáneamente.

**¿Qué hace setMaxStreams()?**

El método `setMaxStreams()` establece el número máximo de flujos de audio que SoundPool puede reproducir simultáneamente. En este proyecto se configura con un valor de 4, permitiendo reproducir hasta cuatro efectos al mismo tiempo.

## Nivel 2 — Música de fondo
- Reproducción de música mediante MediaPlayer.
- Reproducción en bucle mediante `setLooping(true)`.
- Controles Play, Pausa y Stop.
- Control de volumen mediante SeekBar (0-100).

## Reto — Funcionalidades adicionales
- Control de velocidad de los efectos entre 0,5x y 2,0x.
- Interruptor de silencio para música y efectos.
- Creación de SoundPool en `onStart()`.
- Liberación de recursos en `onStop()`.
