# Downtify para OnePlus Watch 4 (OPWWE261)

Versión Wear publicada por este fork: `0.3.0-wear.2`. App independiente para Wear OS 3 o posterior; preparada y probada en emulador oficial Wear OS 6, pantalla circular de 466 × 466 y densidad 320. El OnePlus Watch 4 físico y tu servidor particular necesitan la prueba de aceptación del final de esta guía.

Repositorio de esta adaptación: [merastarchaser/downtify-wear](https://github.com/merastarchaser/downtify-wear). Proyecto original: [henriquesebastiao/downtify-android](https://github.com/henriquesebastiao/downtify-android), de Henrique Sebastião y colaboradores. Consulta [NOTICE.md](../NOTICE.md).

Commit de origen: `b96261f11aed540aec471701fc8c086734549c25`. El módulo nuevo es `wear`; comparte los módulos de datos, red y reproductor originales. El tag `v0.3.0-wear.2` identifica el código distribuido.

## Novedades de wear.2

- Carátula a pantalla completa, progreso ondulado animado alrededor de Play/Pausa y tres botones translúcidos: cola, volumen y opciones.
- La corona controla el volumen en el reproductor y en la pantalla de volumen. El despacho se hace desde la actividad Android y también desde Compose para mantenerlo aunque un botón tenga el foco. Los controles táctiles +/− se conservan en una columna vertical.
- Los tres puntos en cada canción de Home, Search y Library abren su menú; «Descargar canción» guarda solo esa pista. No hay una segunda tarjeta por canción.
- Home muestra playlists con sus carátulas y canciones que no pertenecen a ninguna playlist normal. El catálogo de Home se oculta cuando el servidor deja de estar disponible; Library y Downloads conservan lo descargado.
- Desde Search, las canciones que aún no existen en el servidor tienen una solicitud persistente: se solicitan al servidor y, al aparecer en la biblioteca, se descargan individualmente al reloj. Downloads muestra las solicitudes pendientes y permite cancelarlas o reintentarlas desde sus tres puntos.
- Una canción guardada individualmente permanece aunque se quite la descarga de su playlist o álbum. Si se quita su descarga individual pero sigue en una colección guardada, conserva una sola copia.
- Actualización por `adb install -r`, con el mismo identificador y firma local que wear.1. No desinstales wear.1 para actualizar.

## 1. Lo que está incluido

- Las cuatro pestañas Home, Search, Library y Downloads; navegación horizontal, listas para pantalla circular, desplazamiento con corona donde el hardware lo expone y gesto lateral para volver.
- Enlace por dirección/IP y después usuario/contraseña o código de 8 caracteres, con los mismos endpoints, token cifrado y comprobación de identidad del servidor que Android. No depende de instalar la app en un teléfono. El reloj no necesita cámara para el enlace por código.
- Biblioteca sincronizada en Room: canciones, artistas, álbumes, playlists y Me gusta. Library muestra por defecto lo descargado; el filtro permite consultar toda la biblioteca mientras estás en casa.
- Guardar canciones individuales, álbumes, playlists y Me gusta en el reloj. Archivos persistentes, descarga secuencial reanudable, indicador de completos/total, límite de espacio y reintento manual. Las canciones compartidas por varias colecciones ocupan una sola copia.
- Colas offline formadas solo por canciones completas cuando está activado «Solo descargado». El audio local tiene prioridad sobre el streaming incluso al haber Wi-Fi.
- Reproductor con controles grandes, anterior/siguiente, pausa/reanudar, progreso, volumen con corona, opciones de búsqueda temporal, aleatorio, repetición, Me gusta y cola. Reproducción mediante Media3 y servicio foreground, sesión del sistema y botones de medios de auriculares.
- Carátulas solicitadas a 600 px y guardadas a un máximo de 480 px, decodificación limitada y copias persistentes para música descargada; caché de imágenes en RAM limitada a 8 MiB. Se intenta usar audio offload cuando el dispositivo/formato soporta reproducción continua y la normalización está apagada. No se fuerza si el hardware no lo soporta.
- Búsqueda del catálogo y resolución de enlaces, peticiones de descarga al servidor, recomendaciones, canciones similares, podcasts online, favoritos de playlists y papelera para cuentas administradoras en servidores compatibles.
- Sin consultas ni descargas de letras desde la interfaz Wear.

Esta adaptación prioriza el uso de música offline. No es una certificación de equivalencia completa con cada opción visual del teléfono. Se omiten cámara/QR, Android Auto y personalización de tema/fuentes propia del móvil. Los podcasts conservan el comportamiento online de la base: «descargado en el servidor» no significa «guardado en el reloj». Las operaciones online dependen de las capacidades de tu versión de servidor. Las copias de música se guardan en calidad original; no se ha añadido transcodificación de los archivos offline.

## 2. Conectar Mac y reloj

Prepara Android SDK Platform-Tools (incluido con Android Studio) y descarga la APK desde [Releases](https://github.com/merastarchaser/downtify-wear/releases). Los ejemplos suponen estos destinos; ajústalos si utilizas otros:

- ADB: `$HOME/Library/Android/sdk/platform-tools/adb`
- Proyecto: `$HOME/src/downtify-wear`
- APK: `$HOME/Downloads/Downtify-Wear-0.3.0-wear.2.apk`

1. Conecta el Mac y el reloj al mismo Wi-Fi de casa. Evita una red de invitados con aislamiento entre dispositivos. Mantén el reloj despierto durante el enlace.
2. En el reloj abre **Ajustes → Opciones de desarrollador**. Activa **Depuración ADB** si aparece y **Depuración inalámbrica**. Los nombres pueden variar ligeramente con OxygenOS Watch.
3. Entra en **Depuración inalámbrica → Enlazar dispositivo con código**. Anota la dirección **IP:puerto de enlace** y el código de seis dígitos.
4. En Terminal ejecuta este comando, sustituyendo el ejemplo por los datos del reloj:

   ```bash
   export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
   adb pair 192.168.1.50:37099
   ```

5. Introduce el código de seis dígitos cuando lo solicite Terminal. Debe indicar que el enlace fue exitoso.
6. Vuelve a la pantalla principal de **Depuración inalámbrica** del reloj. Anota su dirección **IP:puerto de depuración**. Este puerto normalmente es distinto al de enlace y puede cambiar al desactivar/activar la depuración.
7. Conecta y comprueba el dispositivo:

   ```bash
   adb connect 192.168.1.50:44225
   adb devices -l
   adb -s 192.168.1.50:44225 shell getprop ro.product.model
   ```

   Debe aparecer con estado `device`; comprueba que el modelo corresponde a tu reloj. Si aparece `unauthorized`, acepta el aviso en él. No hace falta reiniciar ni restablecer el reloj.

## 3. Instalar el APK

Conserva en los siguientes comandos la dirección de depuración que acabas de comprobar:

```bash
adb -s 192.168.1.50:44225 install -r "$HOME/Downloads/Downtify-Wear-0.3.0-wear.2.apk"
adb -s 192.168.1.50:44225 shell am start -n com.henriquesebastiao.downtify.wear/.MainActivity
```

Debe responder `Success`. Acepta las notificaciones de Downtify en el reloj para los controles de reproducción y las descargas.

También puedes ejecutar el asistente del repositorio, que enlaza, comprueba que el destino es un reloj e instala. Descarga antes la APK en `dist/` del clon o define `DOWNTIFY_WEAR_APK` con su ruta:

```bash
cd "$HOME/src/downtify-wear"
./scripts/install-wear.sh 192.168.1.50:37099 192.168.1.50:44225
```

El código ADB de seis dígitos conecta Mac y reloj. Es independiente del código Downtify de ocho caracteres que se usa a continuación.

## 4. Enlazar con tu servidor Downtify

1. Abre Downtify en el reloj, todavía conectado al Wi-Fi de casa.
2. Introduce la dirección que usarías en el Android original, incluyendo protocolo y puerto: por ejemplo `http://192.168.1.20:8000`. Es un ejemplo: usa la IP y puerto reales. `localhost` en el reloj se refiere al propio reloj.
3. Pulsa **Continuar**. Si tu servidor admite contraseña, introduce tu usuario y contraseña o elige **Usar código de enlace**.
4. Para el código, abre Downtify web en tu Mac y entra en **Ajustes → Apps → Enlazar app**. Genera un código y escríbelo en el reloj. El servidor debe registrar el reloj como un dispositivo nuevo; no copies el token de otro dispositivo.
5. Espera a la primera sincronización. Comprueba los álbumes y playlists en Library, desactivando **Solo descargado** para ver lo que todavía está únicamente en el servidor.

El reloj conserva su asociación y biblioteca aunque pierda Wi-Fi. No cierres la sesión ni desvincules el servidor para salir de casa. Una IP reservada para el servidor en tu router evita cambios de dirección.

## 5. Preparar la música para salir sin conexión

1. Para una canción, abre sus tres puntos en Home, Search o Library y elige **Descargar canción**. Para una colección, en **Library** desactiva **Solo descargado** y elige el álbum o playlist.
2. Ábrelo y pulsa **Guardar en el reloj**. También puedes guardar Me gusta.
3. Abre **Downloads**. Espera hasta que aparezca `N/N completas` para cada colección. Una solicitud pendiente o una descarga en el servidor no sirve todavía para escuchar sin conexión.
4. Si quedan canciones pendientes, comprueba Wi-Fi y acceso al servidor. Usa **Reintentar descargas**. Si faltan por el límite de espacio, ajústalo desde Home → Ajustes. Las descargas respetan por defecto la política de red sin coste del sistema; una red Wi-Fi marcada como medida puede dejarlas en espera.
5. Conecta los auriculares **directamente al reloj** desde sus ajustes de Bluetooth.
6. Activa **Solo descargado** en el álbum, playlist o canciones. Reproduce desde ahí antes de salir.

**Descarga individual desde Search:** abre los tres puntos de la canción y elige «Descargar canción». Si aún no está en el servidor, la solicitud permanece guardada hasta que aparezca en la biblioteca; después se copia automáticamente al reloj. Downloads distingue «Preparándose en el servidor» de las canciones ya completas. Para solicitudes de álbumes y enlaces completos, sigue guardando la colección desde Library cuando el servidor termine.

Puedes pulsar el botón del sistema para volver a la esfera o abrir tu app de ejercicio; el servicio mantiene la reproducción. Para volver, usa los controles de medios/actividad en curso de Wear OS o abre Downtify. La corona cambia el volumen dentro del reproductor si el firmware envía eventos de rotación; el botón Volumen abre los controles táctiles verticales. No se reasignan los botones físicos reservados por el sistema.

Las colecciones guardadas siguen los cambios del servidor. Si eliminas una canción de una playlist guardada, desmarcas su descarga o bajas el límite de espacio, sus copias pueden eliminarse si ninguna otra colección las conserva. «Quitar descarga» modifica las copias locales; «Mover a la papelera del servidor» es una acción distinta y pide confirmación dentro de la app.

## 6. Prueba de aceptación en tu OPWWE261

Antes del primer entrenamiento largo:

1. Descarga una playlist pequeña y confirma `N/N completas`.
2. Apaga Wi-Fi del reloj y desconéctalo del teléfono. Conserva Bluetooth para los auriculares; si usas modo avión, vuelve a activar Bluetooth.
3. Abre Library y Downloads: verifica canciones, álbumes y playlists locales. Reproduce, pausa, cambia de canción y busca una posición dentro del audio.
4. Vuelve a la esfera, abre la app de ejercicio y deja sonar varias canciones con pantalla apagada. Recupera los controles de medios y prueba los botones de los auriculares.
5. Reinicia el reloj con Wi-Fi apagado. Abre Downtify y reproduce otra vez desde Library. No debería pedir enlazar el servidor.
6. Vuelve al Wi-Fi de casa, añade otra colección y prueba interrumpir/reanudar una descarga.

Esta prueba confirma Bluetooth real, autonomía, comportamiento de la corona y restricciones específicas de OxygenOS; el emulador no puede certificar esos puntos ni todos los codecs de tu biblioteca.

## 7. Problemas frecuentes

- **`adb pair` falla:** genera un código nuevo y mantén esa pantalla abierta. Usa el puerto de enlace, no el de depuración. Confirma que Mac y reloj no están en redes aisladas.
- **`adb connect` falla tras enlazar:** vuelve a consultar IP y puerto en Depuración inalámbrica. No uses el puerto de enlace para `connect`.
- **Servidor inaccesible:** comprueba IP, puerto, Wi-Fi y que el servidor escuche en la interfaz de red local, no solo en `127.0.0.1`. El enlace original del teléfono sirve como referencia.
- **Pendientes en Downloads:** confirma que el Wi-Fi no esté marcado como red medida, que haya espacio libre y que la canción exista en el servidor. Usa Reintentar descargas.
- **No suena al hacer ejercicio:** verifica que los auriculares estén conectados al reloj y que este siga en modo inteligente/Wear OS. El modo de ahorro extremo puede suspender las apps de terceros. Si OxygenOS ofrece un ajuste de batería para Downtify, permite actividad en segundo plano.
- **Actualización futura:** instala con `adb install -r` y la misma firma. El APK entregado es una compilación personal optimizada firmada con la clave de desarrollo local; conserva esa clave para actualizar sin perder descargas. No desinstales la app como método habitual de actualización: desinstalar borra datos y música local.

## 8. Compilar y revisar

Se usa JDK 21 disponible en Android Studio y el SDK que requiere la base, API 37; el APK Wear tiene `minSdk 30` y `targetSdk 36`, compatible con Wear OS 6. El código compartido mantiene compatibilidad de bytecode JVM 17. La compilación requiere Internet al resolver dependencias nuevas.

```bash
cd "$HOME/src/downtify-wear"
./scripts/build-wear.sh
./scripts/build-wear.sh :wear:assembleRelease :wear:lintRelease
```

El primer comando compila debug y ejecuta pruebas y lint. La release publicada mantiene la firma local de desarrollo de wear.1; reconstruir en otro equipo genera otra firma si no dispones de esa misma clave. Consulta [releasing.md](releasing.md). El segundo genera el APK optimizado en `wear/build/outputs/apk/release/wear-release.apk`. No lo sube a ninguna tienda.

Fuentes oficiales de referencia: [OnePlus Watch 4](https://www.oneplus.com/global/oneplus-watch-4/specs), [depurar Wear OS](https://developer.android.com/training/wearables/get-started/debugging), [audio en Wear OS](https://developer.android.com/media/implement/surfaces/wear-os). Licencia heredada: GPL-3.0; consulta `LICENSE` y conserva el código fuente si compartes una compilación.
