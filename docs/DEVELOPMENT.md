# Desarrollo, compilación y arquitectura

## Requisitos

- JDK 21 para Gradle y pruebas; bytecode JVM 17 para Android.
- Android SDK, plataforma API 37 y herramientas de compilación resueltas por AGP; `platform-tools` para ADB.
- Gradle Wrapper incluido, con versión y dependencias fijadas en el repositorio. No es necesario un Gradle global.
- Acceso a Google Maven/Maven Central para la primera compilación.

Define `ANDROID_HOME` y `JAVA_HOME` o crea un `local.properties` local con `sdk.dir=...`; no lo subas. En Mac puede usarse el JDK de Android Studio. Los comandos del CI son Linux y no dependen de rutas del Mac del mantenedor.

## Compilar

```bash
./gradlew :wear:assembleDebug :app:assembleDebug
./gradlew :wear:assembleRelease
```

Salidas: `wear/build/outputs/apk/debug/wear-debug.apk`, `wear/build/outputs/apk/release/wear-release.apk` y `app/build/outputs/apk/debug/app-debug.apk`. La release local Wear usa la clave de desarrollo del equipo para mantener el comportamiento de wear.1/2; no es una firma de tienda. Los APK debug de CI son artefactos de prueba, no actualizaciones con firma estable. Consulta [releasing.md](releasing.md) antes de distribuir.

El asistente `scripts/build-wear.sh` ofrece valores por defecto para el Mac y ejecuta compilación, tests y lint Wear/compartidos. Es opcional: el CI usa directamente `./gradlew`.

## Verificación

```bash
./gradlew spotlessCheck detekt
./gradlew testDebugUnitTest :core:model:test
./gradlew :wear:lintRelease :app:lintDebug
./gradlew :wear:assembleDebug :app:assembleDebug :wear:assembleRelease
python3 scripts/check-docs.py
```

`spotlessApply` aplica formato. No reduzcas las verificaciones requeridas para fusionar un PR con fallos; corrige el fallo. Las pruebas de interfaz del teléfono usan Robolectric; la corona tiene además instrumentación Android:

```bash
./gradlew :wear:assembleDebug :wear:assembleDebugAndroidTest
adb -s SERIAL_EMULADOR install -r wear/build/outputs/apk/debug/wear-debug.apk
adb -s SERIAL_EMULADOR install -r wear/build/outputs/apk/androidTest/debug/wear-debug-androidTest.apk
adb -s SERIAL_EMULADOR shell am instrument -w com.henriquesebastiao.downtify.wear.test/androidx.test.runner.AndroidJUnitRunner
```

La instrumentación no es un check automático del CI Linux sin emulador. Los resultados históricos y límites están en [WEAR-V2-VALIDATION.md](WEAR-V2-VALIDATION.md).

## Módulos

```text
:wear ──► :core:player ──► :core:data ──► :core:network ──► :core:model
:app  ──► :core:player
      ──► :core:data
      ──► :core:designsystem
```

- `core:model`: modelos y planes puros; contextos de reproducción y conservación, incluido Track individual.
- `core:network`: contratos, DTO, API y WebSocket del servidor original.
- `core:data`: Room, sesión, sincronización, WorkManager, descargas y carátulas offline.
- `core:player`: Media3, sesión multimedia, reproducción local/streaming, cola y servicio foreground.
- `wear`: pantallas Compose Wear, `CrownVolume`, campo Search nativo y `SongDownloads` para solicitudes individuales persistentes.
- `app`/`core:designsystem`: interfaz del teléfono y componentes Material heredados.

No inventes endpoints. Mantén el contrato del servidor, las migraciones de datos y la selección de archivos completos para offline. Un cambio compartido debe seguir compilando ambos clientes.

## Datos de demostración y capturas

`scripts/testing/fixture_server.py` genera respuestas, audio y carátulas sintéticas en un entorno local de prueba. No apunta al servidor del usuario. `device_smoke.py` y `review_capture.py` son auxiliares para el emulador aislado; contienen un serial y un puerto del escenario de captura, no son pruebas genéricas para ejecutar contra un reloj personal. Léelos antes de usarlos y cambia el destino conscientemente. Algunas pruebas reinician la app o modifican datos del fixture.

Las capturas publicadas son las de wear.2; cambiar únicamente documentación/CI no se presenta como un rediseño. Para añadir capturas, conserva origen, versión, tamaño de pantalla y contexto de pruebas en [SCREENSHOTS.md](SCREENSHOTS.md).

## Publicación y seguridad

No incluyas `local.properties`, `.emulators`, caches, claves, tokens ni bibliotecas musicales. La APK y los paquetes fuente se adjuntan a Releases; no se guardan en Git. [CONTRIBUTING.md](../CONTRIBUTING.md) define el flujo de ramas y [GITHUB-GOVERNANCE.md](GITHUB-GOVERNANCE.md) las reglas activas de main.
