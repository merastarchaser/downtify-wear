# Revisión visual de Downtify Wear 0.3.0-wear.2

Capturas reales de la app en el emulador oficial Wear OS 6, pantalla circular 466 × 466. Los nombres, carátulas y tonos de audio son datos de prueba; no se utilizó el servidor ni la música del usuario. Estas pruebas no certifican su comportamiento en un reloj físico.

Las cuatro pestañas se mantienen. Los cambios se entregan para revisar la UI antes de actualizar el reloj.

## Home online: playlists

![Inicio y pestañas](wear-v2/home-top.png)

![Home con playlists](wear-v2/home-playlists.png)

Las playlists tienen carátula y menú de tres puntos. Home también muestra las canciones fuera de playlists; el catálogo se oculta al perder acceso al servidor.

## Home: canciones sin playlist

![Canciones sin playlist](wear-v2/home-singles.png)

Una sola fila por canción, con carátula y opciones a la derecha.

## Search

![Search](wear-v2/search.png)

La descarga individual puede empezar en el catálogo del servidor. La solicitud se conserva al cerrar la app y termina copiando solo esa canción al reloj cuando el servidor la tenga.

## Library

![Library](wear-v2/library.png)

![Canciones de la biblioteca](wear-v2/library-songs.png)

## Menú individual

![Descargar canción](wear-v2/song-menu.png)

Los menús se abren al pulsar los tres puntos. No añaden una tarjeta de acciones debajo de cada canción.

## Downloads

![Colecciones descargadas](wear-v2/downloads-top.png)

![Downloads](wear-v2/downloads.png)

Las canciones individuales y las solicitudes pendientes se muestran junto a las colecciones descargadas.

## Reproductor

![Reproductor](wear-v2/player.png)

Carátula completa de fondo, sombreado para legibilidad, progreso ondulado animado y tres accesos translúcidos inferiores: cola, volumen y opciones. La animación se detiene al pausar.

La [grabación de 8 segundos](wear-v2/player-animation.mp4) permite revisar el movimiento del progreso.

![Cola de reproducción](wear-v2/queue.png)

![Opciones del reproductor](wear-v2/player-options.png)

## Volumen

![Volumen](wear-v2/volume.png)

Corona para subir/bajar volumen desde el reproductor o esta pantalla. Los botones + y − se mantienen en vertical con una barra de nivel.

## Sin acceso al servidor

![Home sin servidor](wear-v2/home-offline.png)

![Biblioteca offline](wear-v2/library-offline.png)

![Downloads offline](wear-v2/downloads-offline.png)

El catálogo de Home desaparece; la biblioteca y las descargas permanecen disponibles.

## Actualizar después de revisar las capturas

La nueva APK conserva el mismo identificador y firma que wear.1. Usa el puerto de depuración actual del reloj (normalmente distinto del puerto de enlace):

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb connect IP_RELOJ:PUERTO_DEPURACION
adb -s IP_RELOJ:PUERTO_DEPURACION install -r "$HOME/Downloads/Downtify-Wear-0.3.0-wear.2.apk"
adb -s IP_RELOJ:PUERTO_DEPURACION shell am start -n com.henriquesebastiao.downtify.wear/.MainActivity
```

Si el Mac aún no está enlazado, usa primero `adb pair IP_RELOJ:PUERTO_ENLACE` e introduce el código de seis dígitos mostrado en Depuración inalámbrica del reloj. La guía `WEAR-OS-ES.md` conserva el paso a paso completo.
