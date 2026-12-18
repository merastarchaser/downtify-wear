# Downtify Wear

**Tu música de Downtify en el reloj, también cuando sales de casa sin conexión.**

Adaptación independiente para Wear OS, mantenida por [Johan Mera (@merastarchaser)](https://github.com/merastarchaser), basada en [Downtify Android](https://github.com/henriquesebastiao/downtify-android) de [Henrique Sebastião](https://github.com/henriquesebastiao) y sus colaboradores. Se conserva el cliente Android para teléfono y se añade un cliente autónomo para reloj. **No es una publicación oficial del proyecto original ni de OnePlus.**

[Descargar APK Wear](https://github.com/merastarchaser/downtify-wear/releases/latest) · [Instalación y uso](docs/WEAR-OS-ES.md) · [Todas las funciones](docs/FEATURES.md) · [Galería](docs/SCREENSHOTS.md) · [Créditos](NOTICE.md)

## Las dos aplicaciones

| | Wear OS (`:wear`) | Android para teléfono (`:app`) |
| --- | --- | --- |
| Propósito | Música desde el reloj, con prioridad offline | Biblioteca y funciones del cliente original para móvil |
| Sistema mínimo | Wear OS 3 / Android API 30 | Android 8 / API 26 |
| Identificador release | `com.henriquesebastiao.downtify.wear` | `com.henriquesebastiao.downtify` |
| Navegación | Home, Search, Library y Downloads | Home, Search, Library y menú lateral |
| Este release | APK Wear y código fuente | Código y compilación; no incluye una APK nueva de teléfono |

Ambas requieren tu propio [servidor Downtify](https://github.com/henriquesebastiao/downtify). Descargar en el servidor y guardar en el reloj son operaciones distintas.

## Capturas Wear

Capturas reales del emulador oficial Wear OS 6, circular, 466 × 466. Los títulos, audio y carátulas son datos sintéticos del fixture; no contienen la biblioteca privada del usuario.

| Reproductor | Volumen y corona | Playlists |
| --- | --- | --- |
| ![Reproductor ondulado](docs/wear-v2/player.png) | ![Volumen vertical](docs/wear-v2/volume.png) | ![Home con playlists](docs/wear-v2/home-playlists.png) |

| Search | Library | Downloads |
| --- | --- | --- |
| ![Search](docs/wear-v2/search.png) | ![Library](docs/wear-v2/library-songs.png) | ![Downloads](docs/wear-v2/downloads.png) |

La [galería completa](docs/SCREENSHOTS.md) añade menús, cola, opciones y pantallas offline, un video del progreso y referencias del teléfono atribuidas al proyecto original.

## Funciones principales

- **Offline:** canciones individuales, álbumes, playlists y Me gusta en el almacenamiento del reloj. Library y Downloads permiten reproducir copias completas sin servidor; los archivos compartidos no se duplican.
- **Descarga individual:** ⋮ en Home, Search o Library. Si el servidor aún debe preparar la canción, la solicitud se conserva y la copia al reloj empieza cuando aparece en la biblioteca.
- **Home online:** playlists con carátula y canciones fuera de playlists normales; el catálogo se oculta si el servidor queda inaccesible.
- **Reproductor circular:** fondo con carátula completa, progreso ondulado animado, anterior/siguiente, Play/Pausa y botones translúcidos de cola, volumen y opciones.
- **Volumen:** corona desde el reproductor o Volumen; controles +/− verticales. El firmware debe emitir eventos rotatorios compatibles.
- **Segundo plano:** servicio Media3, sesión multimedia del sistema y controles de auriculares conectados directamente al reloj.
- **Enlace autónomo:** dirección/IP del servidor y cuenta o código de Downtify; no requiere instalar el cliente del teléfono.
- **Online adicional:** búsqueda, enlaces compatibles, recomendaciones, similares, podcasts y papelera para administradores, según las capacidades del servidor.
- **Recursos:** carátulas persistentes de hasta 480 px, caché RAM de imágenes de 8 MiB y audio en calidad original. La interfaz Wear no consulta ni descarga letras.

La [matriz de funciones](docs/FEATURES.md) describe cómo usar cada opción, su disponibilidad offline y las diferencias frente al teléfono.

## Empezar

1. Descarga `Downtify-Wear-0.3.0-wear.2.apk` de [Releases](https://github.com/merastarchaser/downtify-wear/releases).
2. Enlaza el Mac con Depuración inalámbrica e instala con `adb install -r`; sigue [la guía](docs/WEAR-OS-ES.md).
3. Abre Downtify e introduce la dirección completa del servidor, por ejemplo `http://192.168.1.20:8000`. Registra el reloj como dispositivo independiente.
4. Descarga música en casa y espera a que Downloads indique archivos completos. Una solicitud pendiente todavía no es audio offline.
5. Conecta auriculares al reloj y prueba Library con Wi-Fi apagado antes de salir.

El código ADB de seis dígitos enlaza Mac y reloj. El de ocho caracteres de Downtify enlaza la aplicación con el servidor. No son intercambiables.

## Desarrollo, contribuciones y releases

Requiere JDK 21 y Android SDK API 37. Wear compila con API 37 y usa `targetSdk 36`.

```bash
git clone https://github.com/merastarchaser/downtify-wear.git
cd downtify-wear
./gradlew :wear:assembleDebug :app:assembleDebug
./gradlew spotlessCheck detekt testDebugUnitTest :core:model:test :wear:lintRelease :app:lintDebug
```

[Desarrollo y arquitectura](docs/DEVELOPMENT.md) · [Contribuir](CONTRIBUTING.md) · [Protección de main y excepción OWNER](docs/GITHUB-GOVERNANCE.md) · [Releases](docs/releasing.md) · [Seguridad](SECURITY.md)

## Verificación y límites

Wear se probó en el emulador oficial Wear OS 6: 264 pruebas unitarias de los módulos compartidos/Wear, una prueba nativa de volumen con corona, descargas individuales, recuperación tras reiniciar, actualización sin borrar datos y reproducción offline en segundo plano. Son resultados históricos documentados en [verificación wear.2](docs/WEAR-V2-VALIDATION.md); el CI vuelve a validar cada PR.

El objetivo es OnePlus Watch 4 OPWWE261. Corona física, Bluetooth, batería y ejecución durante un entrenamiento requieren la [prueba en el reloj](docs/WEAR-OS-ES.md#6-prueba-de-aceptación-en-tu-opwwe261). Los podcasts son online. Wear omite letras, QR, Android Auto y personalización visual del teléfono. No se afirma certificación del fabricante ni equivalencia total de interfaces.

## Autoría y licencia

**GNU GPL versión 3**, texto íntegro en [LICENSE](LICENSE). Se conserva el historial desde el commit base [`b96261f`](https://github.com/henriquesebastiao/downtify-android/commit/b96261f11aed540aec471701fc8c086734549c25), los avisos y el crédito a los autores originales. La adaptación Wear se identifica por separado en [NOTICE.md](NOTICE.md), junto a los créditos de PixelPlayer y otras referencias visuales. Cada APK publicada incluye su código fuente correspondiente. La licencia del código no concede derechos sobre música, marcas o servicios de terceros. Software sin garantía, según LICENSE.

<details>
<summary>README heredado: cliente Android original, funciones y créditos</summary>

El siguiente contenido describe el proyecto original; sus enlaces de descarga y soporte pertenecen a Henrique Sebastião. Para las APK de este fork usa el enlace Releases de arriba. Las capturas de teléfono siguientes son del README original, no nuevas capturas de esta adaptación.

# Downtify for Android (upstream)

The official Android client for [Downtify](https://github.com/henriquesebastiao/downtify), the self-hosted music server. It finds your server on the home network (or takes an address you type), signs in with your Downtify account, syncs the library and streams it — original quality on Wi-Fi, transcoded on mobile data — with the system media notification, lock screen and Bluetooth controls.

> [!IMPORTANT]
> This app is currently in the development and testing phase; it will contain bugs. Integration with Downtify is also still being developed and tested.

## Screenshots

<img width="30%" vspace="20" src="https://github.com/user-attachments/assets/dd1fc199-a8d1-454b-84c6-3fbb96822c7a" />
<img width="30%" vspace="20" src="https://github.com/user-attachments/assets/8ea1042a-a4dc-416d-9752-8939f55741e4" />
<img width="30%" vspace="20" src="https://github.com/user-attachments/assets/c86efa10-362d-4794-a19a-a5097a0fc084" />

# Download

Downtify Android is available on GitHub Releases page.  

[<img height="75" src="https://github.com/user-attachments/assets/ea9ecc83-372a-4ef5-8595-1423873f2faf" />](https://github.com/henriquesebastiao/downtify-android/releases)
[<img height="75" src="https://github.com/user-attachments/assets/33762cb0-6efe-4082-bd45-56c49fb0cc27" />](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.henriquesebastiao.downtify%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhenriquesebastiao%2Fdowntify-android%22%2C%22author%22%3A%22henriquesebastiao%22%2C%22name%22%3A%22Downtify%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22includeDrafts%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22filterReleaseTitlesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22invertReleaseTitlesFilter%5C%22%3Afalse%2C%5C%22filterReleaseNotesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22invertReleaseNotesFilter%5C%22%3Afalse%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22sortMethodChoice%5C%22%3A%5C%22date%5C%22%2C%5C%22useLatestAssetDateAsReleaseDate%5C%22%3Afalse%2C%5C%22releaseTitleAsVersion%5C%22%3Afalse%2C%5C%22versionExtractionRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22matchGroupToUse%5C%22%3A%5C%22%5C%22%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22releaseDateAsVersion%5C%22%3Afalse%2C%5C%22useVersionCodeAsOSVersion%5C%22%3Afalse%2C%5C%22apkFilterRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22invertAPKFilter%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Atrue%2C%5C%22includeZips%5C%22%3Afalse%2C%5C%22zippedApkFilterRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22includeTarballs%5C%22%3Afalse%2C%5C%22tarballedApkFilterRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22minimumUpdateAgeDays%5C%22%3A%5C%22%5C%22%2C%5C%22exemptFromBackgroundUpdates%5C%22%3Afalse%2C%5C%22skipUpdateNotifications%5C%22%3Afalse%2C%5C%22refreshBeforeDownload%5C%22%3Afalse%2C%5C%22detectionDateAsReleaseDate%5C%22%3Afalse%2C%5C%22trackOnly%5C%22%3Afalse%2C%5C%22appName%5C%22%3A%5C%22%5C%22%2C%5C%22appAuthor%5C%22%3A%5C%22%5C%22%2C%5C%22shizukuPretendToBeGooglePlay%5C%22%3Afalse%2C%5C%22allowInsecure%5C%22%3Afalse%2C%5C%22allowedSigningCertHashes%5C%22%3A%5C%22%5C%22%2C%5C%22about%5C%22%3A%5C%22%5C%22%2C%5C%22updateHealthStaleRelease%5C%22%3A%5C%22%5C%22%2C%5C%22updateHealthStaleVersion%5C%22%3A%5C%22%5C%22%2C%5C%22updateHealthFailedChecks%5C%22%3A%5C%22%5C%22%2C%5C%22updateHealthArchived%5C%22%3A%5C%22%5C%22%2C%5C%22updateHealthFilteredReleases%5C%22%3A%5C%22%5C%22%2C%5C%22github-creds%5C%22%3A%5C%22%5C%22%2C%5C%22GHReqPrefix%5C%22%3A%5C%22%5C%22%2C%5C%22checkRepoRename%5C%22%3Afalse%7D%22%2C%22overrideSource%22%3A%22GitHub%22%7D
)

## Android Auto

Android Auto can browse playlists, liked songs, artists, albums, tracks and completed offline downloads through the app's media library. Set up and sync the app on the phone first, then open **Downtify** in Android Auto's launcher. A separate test build may be named **Downtify Preview**.

**Installing an APK from GitHub, Obtainium or a download link:** Android Auto may hide it until its own **Unknown sources** developer option is enabled. Allowing Android to install APKs is a different setting. While parked:

1. Open Android Auto settings on the phone and scroll to **Version**. Tap it to show the version/permission information, then tap that section ten times to enable developer settings; confirm if asked.
2. In the overflow menu, open **Developer settings** and enable **Unknown sources**.
3. Open **Customize launcher**, check **Downtify** (or the installed test build's name), then reconnect Android Auto.

This is an Android Auto installation-source requirement; signing an APK or changing the app's code cannot remove it. Google's supported alternative is installation from a trusted source, such as Google Play, including an internal test track. See the [official testing requirements](https://developer.android.com/training/cars/testing#unknown-sources). This does not announce a Play Store release of Downtify.

Opening the library does not start music. Android Auto/your receiver chooses the last media source and requests playback; Downtify does not force itself over another player. See [Android Auto setup, troubleshooting and validation](docs/android-auto.md) for missing apps, resumption and tests.

## Languages, fonts and theme

- **Languages:** the same eight as the Downtify web app — Bulgarian, English, French, Greek, Hungarian, Portuguese (Brazil), Spanish and Turkish. The app follows the phone's language and falls back to English when it isn't one of these. On Android 13+ the language can also be set per app (**Settings › Appearance › Language** opens Android's own screen for it).
- **Fonts** (Settings › Appearance › Font): Google Sans Flex in its rounded cut, as on Pixel phones (the default), Downtify classic (Sora and DM Sans) or the system font. Google fonts are fetched by Play services; without it the system font is used.
- **Theme:** follow system, dark or light, optional wallpaper colors (Android 12+) and **Pure black** for OLED screens in the dark theme.
- **About** (Settings › About Downtify): version (tap to copy), bug reports, source code, the GPL-3.0 license, the terms and disclaimer, and ways to support the project.

## Playback level

Settings → Playback → loudness normalization offers Normal, Louder and Maximum, with measured peak protection. See [playback level](docs/volume-and-server-pause.md).

## Requirements

- JDK 17 or newer (the build targets Java 17).
- Android SDK with platform 37 (`compileSdk`/`targetSdk` 37, `minSdk` 26). Gradle installs missing platforms on first build when `sdk.dir` in `local.properties` points at a writable SDK.
- A Downtify server **3.1.0 or newer** (mobile API v1, pairing). Signing in with a username and password needs a server newer than 3.7.0 (`password_sign_in` in `GET /api/server/info`); older ones pair with a code.

## Build

```bash
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # onto a connected device or emulator
./gradlew build                  # everything: compile, unit tests, Android lint
./gradlew detekt spotlessCheck   # static analysis and formatting
./gradlew spotlessApply          # fix formatting
```

The debug build installs as `com.henriquesebastiao.downtify.debug`, so it sits next to a release build. `assembleRelease` is signed with the debug key (there's no release keystore in the repo) — replace the signing config before shipping.

## Pointing it at a server

1. Run Downtify (`make run` or Docker). Note the address you open it at in a browser, e.g. `http://192.168.1.20:8000`.
2. Open the app. Allow **nearby devices / local network** access when asked (Android 17+ needs it to reach anything on your home network).
3. Pick the server under **Found on this network**, or type its address. `192.168.1.20:8000` is enough; `http://` is added for you. HTTPS addresses work too, including behind a reverse proxy with a private CA installed on the phone.
4. Sign in with the username and password you use on the web page. The phone becomes one of that account's paired apps; the password isn't kept on the phone.

   Or pair instead, without typing the password: on the web page, signed in as the account the phone should belong to, open **Settings → Apps → Pair a phone**, then scan the QR code (from the first screen, or **Use a pairing code instead**) or type the 8-character code. A server with sign-in turned off, or older than app sign-in, goes straight to the code.

Notes:

- **Docker:** the default bridge network doesn't carry mDNS, so the server won't show up under "Found on this network". Type the address, or run the container with `network_mode: host`.
- **Emulator:** the host machine is `10.0.2.2` (`http://10.0.2.2:8000`).
- **Plain http** is allowed for any address, because self-hosted servers are usually `http://` on the LAN and Android's network security config can't express "private addresses only". Over http the password and the device token travel unencrypted: fine at home, not across the internet. The connect and sign-in steps warn about a plain-http public address. See `app/src/main/res/xml/network_security_config.xml`.
- **Unpairing** from the web (Settings → Apps → the phone → Unpair) stops playback and sends the app back to the connect screen. **Sign out** in the app's Settings forgets the token on the phone; the web page keeps listing the phone until it's unpaired there.

## Project layout

| Module | What's in it |
|---|---|
| `:app` | Activity, navigation, all screens (`feature/*`), strings |
| `:core:model` | Pure Kotlin: domain types and logic (address normalising, pairing URI, stream policy, grouping, listen counter, LRC parser, search) |
| `:core:network` | OkHttp/Retrofit client for the contract, NSD discovery, WebSocket, Keystore-encrypted session store |
| `:core:data` | Room (library, playlists, likes, recents, listen queue, offline index), DataStore settings, sync, offline downloads, the listen flusher (WorkManager), server search and the server's download queue |
| `:core:player` | Media3 `MediaSessionService`, stream URL resolving, cache, listen and activity tracking, UI-side `PlayerController`, the preview player |
| `:core:designsystem` | Material 3 theme (brand tokens, dark/light, dynamic color), fonts, icons, logo, shared components |
| `build-logic` | Gradle convention plugins |

Conventions for working on the code are in [CLAUDE.md](CLAUDE.md). The server contract the app implements lives in the server repository: `docs/mobile-client-contract.md`.

## Credits

The app follows Material 3 Expressive. Several of its components take their design from [PixelPlayer](https://github.com/PixelPlayerHQ/PixelPlayer), a Material 3 Expressive music player for Android by [theovilardo](https://github.com/theovilardo) and [contributors](https://github.com/PixelPlayerHQ/PixelPlayer/graphs/contributors). Its free and open-source edition is [PixelPlayerOSS](https://github.com/PixelPlayerHQ/PixelPlayerOSS), under GPL-3.0. Thank you for the inspiration.

Inspired by PixelPlayer:

- the type scale with Google Sans Flex's rounded cut, the large page titles and the wide hero title;
- page headers with round back and action buttons, the tinted Library header and its pill tabs;
- grouped lists with large outer and small inner corners, and the settings' value tags;
- the floating navigation bar, with the option of a full-width one;
- the side menu opened from Home's menu button;
- the library's one-row title, its icon buttons, its sort sheet and its scrollbar;
- the song that's playing drawn as a pill with a round cover;
- the mini player:
  - joined to the floating bar as one group;
  - its title sliding when it doesn't fit;
  - its previous, play/pause and next buttons;
- Now Playing and the mini player in the colors of the cover.

These are designs, not code: Downtify implements them in its own components (`:core:designsystem`) and includes no PixelPlayer source.

## License

GPL-3.0 — see [LICENSE](LICENSE).

Android Auto stability: see [the diagnostic and receiver acceptance checklist](docs/android-auto.md#stability-follow-up-full-phone-freeze-report). Launcher visibility and unit tests alone do not validate a full-phone freeze fix.

</details>
