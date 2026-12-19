# Verificación de Downtify Wear

Fecha local: 3 de noviembre de 2026 (America/Bogota).

Base: `henriquesebastiao/downtify-android`, commit `b96261f11aed540aec471701fc8c086734549c25`; clon seguido de `git pull --ff-only` (ya actualizado). Rama de trabajo `codex/wear-os`.

## Comprobaciones automatizadas

| Módulo | Pruebas aprobadas |
| --- | ---: |
| core:model | 104 |
| core:network | 36 |
| core:data | 64 |
| core:player | 44 |
| wear | 3 |
| **Total** | **251** |

Se ejecutaron las pruebas del código compartido y el módulo Wear, compilación debug y release, Android Lint y verificación de firma del APK. Lint no tiene errores; conserva avisos, entre ellos los componentes de medios exportados que necesita el sistema y recomendaciones de estilo/recursos.

Las pruebas añadidas cubren colas sin fallback a streaming cuando no hay copias completas, conservación del orden y duplicados de playlists, respuestas HTTP parciales que aún no alcanzan el total y rechazo de HTML de portales de Wi-Fi como si fuese audio. La base ya comprueba reanudación por Range, archivos vacíos/corruptos, persistencia de reproducción, migraciones y contratos de red.

## Prueba real en emulador

Imagen oficial Google Wear OS 6 / Android API 36 / ARM64, pantalla circular 466 × 466, densidad 320. Dispositivo aislado `Downtify_Wear_6`; no se modificó ningún AVD existente.

Se utilizó `scripts/testing/fixture_server.py`: servidor local en loopback, biblioteca ficticia, dos tonos WAV generados de 90 segundos y una carátula sintética. No se accedió a música ni credenciales del usuario.

1. Instalación por ADB: `Success`.
2. Permiso de notificaciones y primer arranque.
3. Enlace usando el protocolo original `GET /api/server/info` y `POST /api/auth/pair`, con payload `downtify://pair` de prueba.
4. Sincronización de canciones, álbum, playlist y Me gusta.
5. Navegación Home/Library y filtro «Solo descargado».
6. Guardar álbum: descarga de ambos archivos completos, Worker foreground y petición de carátulas de 300 px. Al principio el emulador solo tenía una conexión celular medida: las descargas esperaron, como exige la política. Al conectar AndroidWifi, ambas se completaron.
7. Reproducción local: MediaSession `PLAYING`, posición avanzando y cola de dos canciones.
8. Salir a la esfera: la sesión continuó activa y avanzó la posición.
9. Se detuvo por completo el servidor de prueba. Se cerró el proceso de la app y se volvió a abrir: permanecieron asociación, biblioteca y audio descargado.
10. Instalación del APK release optimizado mediante `install -r`: `Success`, conservando las descargas.
11. Arranque del release sin servidor: recuperó la cola pausada. Al reanudar, reprodujo y avanzó automáticamente a la segunda canción; MediaSession indicó `PLAYING`, sin error, con posición superior a 27 segundos en la segunda canción.
12. Inspección visual del reproductor, incluyendo controles de transporte, indicador offline y acceso a Opciones. Captura: `docs/wear-player.png`.

Durante esta verificación se corrigieron la conexión del controlador antes de cargar la asociación, el acceso inicial a archivos antes de la primera emisión de Room, la limpieza prematura de carátulas antes de cargar la sesión y el recorte del control de Opciones en la pantalla circular.

## Pendiente de comprobar en hardware

No se ha conectado ni instalado en el OPWWE261 físico. La guía `WEAR-OS-ES.md` incluye el paso a paso de ADB y la prueba de aceptación. Permanecen sin certificar: audio Bluetooth real y botones de auriculares, eventos de la corona de OxygenOS, autonomía, políticas de ahorro del fabricante, todos los formatos de audio de la biblioteca real y la interoperabilidad con el servidor del usuario. Las funciones online adicionales no tienen una validación de extremo a extremo contra ese servidor; dependen de sus capacidades y permisos.

La adaptación es una compilación personal para instalación y validación, no una publicación certificada en Google Play ni una promesa de ausencia absoluta de fallos. Las diferencias funcionales respecto al teléfono están descritas en la guía.
