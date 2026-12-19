# Publicar y actualizar Downtify Wear

## Release distribuido

Tag `v0.3.0-wear.2`, APK `Downtify-Wear-0.3.0-wear.2.apk`, identificador `com.henriquesebastiao.downtify.wear`, versionCode 2. Esta publicación es del fork de @merastarchaser; no una release oficial de Henrique Sebastião ni una APK nueva para teléfono.

Se conserva la firma local de desarrollo de wear.1/2 para actualizar las instalaciones existentes. Huella SHA-256 del certificado público:

```text
ad84d2b02bda8b0cb06d5421a26c962a5bc09a4ef2c69827b57b9d0db08c37a2
```

La APK está optimizada con R8 y reducción de recursos, pero la firma es de desarrollo, no de tienda. No se sube el keystore al repositorio ni se cambia de clave silenciosamente. Reconstruir en otro equipo sin esa clave produce una APK con otra firma. Los artefactos debug del CI sirven para pruebas, no para actualizar esta release.

## Contenido de cada publicación

- APK Wear instalable, firmada y verificada.
- `Downtify-Wear-source-wear.2.zip`: código fuente correspondiente, Gradle Wrapper, configuración de compilación, GPL y avisos. Se genera del commit etiquetado, excluyendo secretos/caches/archivos locales.
- `SHA256SUMS.txt`: integridad de APK, fuente y metadatos.
- `BUILD-INFO.json`: versión, commit fuente y huella pública de firma.
- Notas: funciones, compatibilidad, instalación, firma, pruebas realizadas y límites pendientes en hardware.

El tag conserva el código y GitHub ofrece también sus archivos fuente automáticos. No se incluyen música privada ni claves. La distribución conserva [GPL-3.0 y atribución](../NOTICE.md).

## Preparar una actualización

1. Cambia `versionCode` y `versionName` en `wear/build.gradle.kts`; incrementa versionCode para una versión nueva. Mantén coherentes texto de versión, guía, nombres y changelog. No cambies la versión de teléfono si no vas a distribuirlo.
2. Abre un PR a main. Espera los cuatro checks obligatorios y revisión OWNER, o excepción de revisión en un PR propio. Nunca omitas el CI para publicar.
3. Compila desde el commit final de main, usando el equipo/clave estables. Si hay cambios de UI o reproducción, prueba la release optimizada en emulador y hardware según alcance.
4. Verifica firma y actualización con `adb install -r` sobre la versión anterior en un destino de prueba. Confirma datos offline y enlace.
5. Crea el tag sobre ese commit, genera el fuente y checksums, y publica los assets. El flujo manual evita enviar la clave local de desarrollo a un servicio externo.

```bash
./gradlew spotlessCheck detekt testDebugUnitTest :core:model:test \
  :wear:assembleRelease :wear:lintRelease :app:assembleDebug :app:lintDebug

# Sustituye las versiones para una publicación nueva.
git tag -a v0.3.0-wear.2 -m "Downtify Wear 0.3.0-wear.2"
git push origin v0.3.0-wear.2
git archive --format=zip --prefix=downtify-wear/ \
  -o Downtify-Wear-source-wear.2.zip v0.3.0-wear.2
```

Comprueba la APK con el `apksigner` del SDK y calcula SHA-256 con `shasum -a 256` en Mac o `sha256sum` en Linux. Escribe los checksums dentro de la carpeta de assets para que contengan nombres portables, no rutas del equipo.

```bash
gh release create v0.3.0-wear.2 --repo merastarchaser/downtify-wear \
  --verify-tag --title "Downtify Wear 0.3.0-wear.2" \
  --notes-file release-notes.md --draft \
  Downtify-Wear-0.3.0-wear.2.apk Downtify-Wear-source-wear.2.zip \
  SHA256SUMS.txt BUILD-INFO.json
# Tras revisar assets/notas, publicar el borrador:
gh release edit v0.3.0-wear.2 --repo merastarchaser/downtify-wear --draft=false
```

El workflow **Verify published Wear release** descarga los assets públicos, verifica checksums y firma y comprueba que el fuente incluye licencia, avisos y Wrapper. No compila una APK distinta ni sustituye la firmada localmente. También puede ejecutarse manualmente para repetir la auditoría de un tag existente. No reemplaza los checks del PR ni certifica el hardware.

## Instalar sin perder datos

Descarga la APK y los checksums de la misma release. Conserva la firma y usa `adb install -r`, como explica [WEAR-OS-ES.md](WEAR-OS-ES.md). No desinstales como paso de actualización. Un error de firma no se resuelve borrando datos sin explicar sus consecuencias.

## Teléfono

`:app` mantiene su propia versión y configuración de firma heredadas. No publiques una APK con el identificador oficial y una clave diferente como si fuese una actualización oficial. Si se distribuye en el futuro, documenta su firma, canal y convivencia con el original. El release actual publica solamente Wear.
