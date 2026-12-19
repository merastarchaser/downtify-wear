# Verificación de 0.3.0-wear.2

Fecha local: 3 de noviembre de 2026, America/Bogota. Pruebas en el emulador oficial Wear OS 6 / API 36 / ARM64, pantalla circular 466 × 466, densidad 320. No se ha conectado ni instalado en el OPWWE261 físico.

## Automatizadas

| Módulo | Pruebas aprobadas |
| --- | ---: |
| core:model | 104 |
| core:network | 36 |
| core:data | 68 |
| core:player | 44 |
| wear | 12 |
| **Total unitarias** | **264** |

Además, `CrownVolumeDeviceTest.rotaryEncoderAdjustsMusicInBothDirections` pasó en el emulador con eventos nativos `SOURCE_ROTARY_ENCODER` / `AXIS_SCROLL`. La prueba verificó que el volumen real del stream de música aumentó un paso y después volvió al valor inicial. El ajuste no depende del foco de un botón hijo. Esta prueba no certifica el sentido o los eventos particulares del hardware de OnePlus.

Las nuevas pruebas cubren acumulación y cambio de sentido de la corona, valores de rotación inválidos, Home vacío al estar offline, canciones fuera de playlists normales, coincidencias de versiones de canciones y selección individual sin duplicar archivos ni borrar los que otra colección conserva. También se comprobó la compilación del módulo Android original al ampliar los tipos de contexto compartidos.

## Extremo a extremo con datos de prueba

Se conservó la instalación anterior y se actualizó mediante ADB `install -r`; permanecieron la asociación, el álbum y sus dos archivos descargados.

La APK final de entrega también se instaló con `install -r` en el emulador. Las capturas de esta revisión corresponden a esa compilación release optimizada con R8 y reducción de recursos. Su firma APK v2 se verificó y coincide con wear.1; ambas usan el certificado local de desarrollo.

- **Home:** dos playlists con carátulas; canciones fuera de playlists con menú de tres puntos. Solo las playlists normales cuentan para decidir qué canciones están fuera de ellas: Me gusta no oculta una canción suelta.
- **Descarga desde Home:** se seleccionó Solar Drift (`test-3`). La base local confirmó un pin `Track:test-3` y un único archivo nuevo. Ocean Drive (`test-4`), del catálogo de prueba, permaneció sin descargar.
- **Search:** se escribió y confirmó Night utilizando las teclas táctiles del teclado del emulador. Se observaron las solicitudes `GET /api/songs/search?query=Night` y `GET /api/albums/search?query=Night`, y los resultados en la UI. El campo usa un editor nativo integrado con el IME de Wear; no depende de una aplicación de teclado adicional.
- **Descarga desde Search:** se eligió Night Drive, que todavía no figuraba en la biblioteca. Hubo exactamente una solicitud `POST /api/download/batch` a las 23:15:02. Se reinició la app mientras la solicitud estaba pendiente; tras el arranque, la sincronización a las 23:15:13 descubrió la canción y a las 23:15:14 se copió `test-5` al reloj. No se repitió la solicitud al servidor.
- **Resultado local:** pines `Track:test-3`, `Track:test-5` y el álbum anterior; archivos completos `test-1`, `test-2`, `test-3`, `test-5`. No se guardó `test-4`.
- **Servidor inaccesible:** se configuró el servidor de prueba para responder 503, conservando Wi-Fi activo. Home ocultó playlists y canciones del catálogo; Library y Downloads siguieron mostrando las copias locales.
- **Reproducción offline:** Solar Drift se reprodujo desde el reloj con el servidor inaccesible. Se verificó búsqueda temporal, acceso a volumen, botones +/−, opciones y cola. MediaSession indicó `PLAYING`, posición superior a 58 segundos y ausencia de error. Se grabó un video de 8 segundos del progreso ondulado. También se volvió a la esfera y se confirmó que la sesión continuaba en `PLAYING` en segundo plano.

Las carátulas, títulos y tonos de audio pertenecen al fixture local; no se utilizó música, credenciales ni el servidor del usuario. Las capturas son de la app ejecutándose, no maquetas.

## Límites de la verificación

Quedan para el OPWWE261 físico: giro de la corona del fabricante, audio Bluetooth real, pantalla apagada durante ejercicio y autonomía. La prueba de Search verifica el fixture compatible; los tiempos y permisos del servidor del usuario pueden variar. Si una búsqueda devuelve varias ediciones indistinguibles de la misma canción, no se selecciona una arbitrariamente: la solicitud puede requerir elegir la edición concreta en Library.

Para actualizar, usa `adb install -r` con la APK wear.2 y conserva la misma firma. La guía de instalación y la revisión visual contienen los comandos y capturas. No desinstales wear.1 como método de actualización.

Referencia de plataforma para la integración del editor: [entrada de texto de Android](https://developer.android.com/develop/ui/compose/text/user-input). El control de corona usa el [eje AXIS_SCROLL](https://developer.android.com/reference/android/view/MotionEvent#AXIS_SCROLL) del framework.
