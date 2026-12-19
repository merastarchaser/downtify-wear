# Manual del cliente Android para teléfono

El módulo `:app` es el cliente heredado de [Downtify Android](https://github.com/henriquesebastiao/downtify-android), de Henrique Sebastião y colaboradores. Este release del fork distribuye la APK Wear; el teléfono se conserva como código fuente compilable, no como una nueva APK anunciada en este release.

## Instalar y enlazar

1. Compila `./gradlew :app:assembleDebug` e instala `app/build/outputs/apk/debug/app-debug.apk` con `adb -s SERIAL_DEL_TELEFONO install -r ...`.
2. La versión debug usa `com.henriquesebastiao.downtify.debug`; puede convivir con la release. Una release del fork firmada con otra clave no actualiza la release oficial del mismo identificador.
3. Abre la app con teléfono y servidor en una red accesible. Descubre el servidor local o introduce su dirección completa, con protocolo y puerto.
4. Inicia sesión con tu cuenta o usa el código/QR de enlace que genere tu servidor web. Registra un dispositivo independiente y espera la sincronización.

## Navegación y reproducción

- **Home:** contenido de biblioteca, accesos y menú lateral. Desde el menú se abren Downloads, ajustes y servicios adicionales.
- **Search:** consulta biblioteca/catálogo y enlaces compatibles. Una descarga solicitada al servidor debe terminar allí antes de poder conservarla localmente.
- **Library:** canciones, artistas, álbumes, playlists y Me gusta; abre una colección y elige una pista para reproducir.
- **Mini reproductor:** anterior, Play/Pausa y siguiente; tócalo para expandir el reproductor. La superficie toma colores de la carátula.
- **Reproductor:** cola, progreso, búsqueda temporal, aleatorio, repetición, favoritos y letras cuando el servidor las proporciona. Las letras del teléfono se mantienen; están omitidas solo en Wear.
- **Segundo plano:** notificación multimedia, pantalla de bloqueo y controles Bluetooth mediante Media3. Los auriculares del teléfono y los del reloj se vinculan a su dispositivo respectivo.

## Offline

Conserva colecciones desde la biblioteca y revisa Downloads hasta confirmar archivos completos. Los límites de almacenamiento y políticas de red pueden dejar pendientes. Guardar en el servidor no equivale a tener una copia en el teléfono. Prueba con la red apagada antes de depender de esas copias. El fork comparte mejoras del motor de descarga y carátulas; el nuevo menú individual diseñado para Wear no se anuncia como un rediseño del teléfono.

## Servicios y ajustes

- Discover/similares y búsqueda remota necesitan servidor.
- Podcasts permite programas, episodios, velocidad y progreso. No se promete conservación offline de episodios.
- Papelera/restauración requiere capacidades administrativas; revisa [music-trash.md](music-trash.md).
- Apariencia: tema claro/oscuro/sistema, color dinámico opcional, negro OLED, fuentes y barra flotante. El cliente mantiene ocho idiomas y selección de idioma por app en Android compatible.
- Normalización y convivencia con otros reproductores: [volume-and-server-pause.md](volume-and-server-pause.md).
- Android Auto: configura primero biblioteca y enlace en el teléfono. Las APK instaladas fuera de tiendas pueden requerir activar Unknown sources en los ajustes de desarrollador de Android Auto; sigue [la guía específica](android-auto.md). Wear no incluye Android Auto.

## Problemas habituales

- Dirección `localhost`: se refiere al propio teléfono; usa la IP real del servidor.
- Sin catálogo: comprueba red, dirección, cuenta y compatibilidad descrita en [server-requirements.md](server-requirements.md).
- APK no actualiza: comprueba identificador y certificado. No desinstales sin asumir que se borran los datos locales.
- Funciones administrativas ausentes: dependen de la cuenta y capacidades del servidor.

Las [capturas del teléfono](SCREENSHOTS.md#teléfono-android-imágenes-del-proyecto-original) proceden del README original. No se repitió toda la aceptación en un teléfono físico para el release Wear. La compilación y los tests del teléfono se incluyen en CI para detectar regresiones compartidas.
