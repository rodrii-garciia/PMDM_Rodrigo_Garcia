# E4 · Grabadora de notas de voz

## 1. Descripción

Aplicación Android desarrollada en Java que permite grabar, almacenar y reproducir notas de voz mediante el micrófono del dispositivo.

La aplicación utiliza `MediaRecorder` para capturar audio y `MediaPlayer` para reproducir la última grabación. También incorpora un cronómetro y un indicador visual del nivel de entrada del micrófono.

## 2. Nivel 1 · Gestión del permiso

Se ha declarado el permiso `RECORD_AUDIO` en el archivo `AndroidManifest.xml`.

La aplicación solicita el permiso en tiempo de ejecución cuando el usuario pulsa el botón **Grabar**.

Se contemplan los siguientes casos:

- Si el permiso ya está concedido, comienza la grabación.
- Si el permiso se había denegado anteriormente, se muestra un diálogo explicando por qué es necesario.
- Si el usuario vuelve a denegarlo, se informa de que no se puede grabar sin el permiso y la aplicación continúa funcionando.

## 3. Nivel 2 · Grabación y reproducción

La aplicación permite grabar notas de voz y reproducir la última grabación realizada.

Las grabaciones se guardan con el siguiente patrón de nombre:

`nota_AAAAMMDD_HHMMSS.m4a`

La configuración de audio utilizada es:

| Parámetro | Configuración |
|---|---|
| Fuente de audio | `MediaRecorder.AudioSource.MIC` |
| Contenedor | MPEG-4 |
| Códec de audio | AAC |
| Extensión | `.m4a` |

Al detener una grabación se muestra el nombre del archivo y su tamaño aproximado en KB.

La reproducción se realiza mediante `MediaPlayer`.

## 4. Reto · Cronómetro, medidor y ciclo de vida

Se han implementado las siguientes funcionalidades adicionales:

- **Cronómetro:** muestra el tiempo transcurrido durante la grabación.
- **Medidor de audio:** representa visualmente la amplitud capturada por el micrófono mediante `getMaxAmplitude()`.
- **Actualización periódica:** el cronómetro y el medidor se actualizan cada 100 ms.
- **Duración mínima:** las grabaciones inferiores a un segundo se descartan. También se controlan los errores que puede producir `MediaRecorder.stop()` al detener una grabación demasiado corta.
- **Segundo plano:** si la aplicación pasa a segundo plano mientras se está grabando, la grabación se detiene automáticamente.

## 5. Almacenamiento

Las grabaciones se guardan en el directorio:

`getExternalFilesDir(Environment.DIRECTORY_MUSIC)`

Ruta dentro del dispositivo:

`Android/data/es.prometeo.pmdm.ud3.e4/files/Music/`

Se utiliza el almacenamiento específico de la aplicación, por lo que no es necesario solicitar permisos adicionales de almacenamiento.

Los archivos se eliminan al desinstalar la aplicación.