# Galería y recorrido visual

## Wear OS

Capturas reales de la app ejecutada en el emulador oficial Wear OS 6, pantalla circular 466 × 466, densidad 320. Los títulos, carátulas y tonos son datos sintéticos del fixture; no se usó la biblioteca privada del usuario. Corresponden a wear.2. Las pantallas se desplazan: los elementos recortados en el borde circular aparecen completos al llevarlos al centro.

| Home y navegación | Playlists con carátulas | Canciones fuera de playlists |
| --- | --- | --- |
| ![Home y cuatro pestañas](wear-v2/home-top.png) | ![Playlists](wear-v2/home-playlists.png) | ![Canciones sueltas](wear-v2/home-singles.png) |

Home muestra el catálogo conectado. Cada playlist y canción tiene su menú ⋮; las filas no duplican tarjetas de acciones.

| Search | Library | Canciones locales |
| --- | --- | --- |
| ![Búsqueda](wear-v2/search.png) | ![Categorías de Library](wear-v2/library.png) | ![Canciones de Library](wear-v2/library-songs.png) |

Search combina búsqueda y acceso a descargas individuales. Library agrupa la biblioteca sincronizada y filtra copias completas para escuchar offline.

| Menú individual | Colecciones descargadas | Canciones individuales |
| --- | --- | --- |
| ![Menú descargar canción](wear-v2/song-menu.png) | ![Colecciones](wear-v2/downloads-top.png) | ![Descargas individuales](wear-v2/downloads.png) |

⋮ → Descargar canción conserva una pista. Downloads permite distinguir colecciones, archivos completos y solicitudes que todavía se preparan en el servidor.

| Reproductor | Volumen | Cola |
| --- | --- | --- |
| ![Carátula y progreso ondulado](wear-v2/player.png) | ![Corona y botones verticales](wear-v2/volume.png) | ![Cola](wear-v2/queue.png) |

| Opciones del reproductor | Home sin servidor | Library offline |
| --- | --- | --- |
| ![Opciones](wear-v2/player-options.png) | ![Home offline](wear-v2/home-offline.png) | ![Biblioteca offline](wear-v2/library-offline.png) |

![Downloads sin servidor](wear-v2/downloads-offline.png)

El catálogo de Home se oculta con el servidor inaccesible. Library y Downloads mantienen el contenido local. El reproductor muestra EN EL RELOJ · OFFLINE cuando usa el archivo local.

### Movimiento del progreso

[Ver el video de ocho segundos](wear-v2/player-animation.mp4). Muestra el contorno ondulado alrededor de Play/Pausa durante reproducción offline; la animación se detiene al pausar.

### Funciones sin captura dedicada

Enlace, ajustes, Descubrir, similares, podcasts y papelera siguen descritos en [FEATURES.md](FEATURES.md) y [la guía](WEAR-OS-ES.md). No se presentan capturas de un servidor real ni se simula la aceptación en hardware. La papelera exige una cuenta administradora y los podcasts necesitan acceso al servidor.

## Teléfono Android: imágenes del proyecto original

Estas tres imágenes ya estaban publicadas por [Henrique Sebastião en el README original](https://github.com/henriquesebastiao/downtify-android/blob/b96261f11aed540aec471701fc8c086734549c25/README.md). Se enlazan con atribución; no son capturas nuevas tomadas para este fork ni pruebas de su funcionamiento en un teléfono físico.

<img width="30%" alt="Captura Android original 1, publicada en el README de henriquesebastiao/downtify-android" src="https://github.com/user-attachments/assets/dd1fc199-a8d1-454b-84c6-3fbb96822c7a" />
<img width="30%" alt="Captura Android original 2, publicada en el README de henriquesebastiao/downtify-android" src="https://github.com/user-attachments/assets/8ea1042a-a4dc-416d-9752-8939f55741e4" />
<img width="30%" alt="Captura Android original 3, publicada en el README de henriquesebastiao/downtify-android" src="https://github.com/user-attachments/assets/c86efa10-362d-4794-a19a-a5097a0fc084" />

[Manual Android](PHONE-ES.md) · [Funciones de ambas aplicaciones](FEATURES.md) · [Créditos](../NOTICE.md)
