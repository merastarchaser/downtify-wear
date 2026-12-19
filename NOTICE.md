# Autoría, procedencia y avisos

## Origen

- Proyecto original: [henriquesebastiao/downtify-android](https://github.com/henriquesebastiao/downtify-android).
- Autor y mantenedor original: [Henrique Sebastião](https://github.com/henriquesebastiao), junto a sus [colaboradores](https://github.com/henriquesebastiao/downtify-android/graphs/contributors).
- Servidor: [henriquesebastiao/downtify](https://github.com/henriquesebastiao/downtify).
- Commit base: `b96261f11aed540aec471701fc8c086734549c25`; se conserva el historial y los avisos existentes.
- Licencia heredada: GNU General Public License versión 3, conservada íntegramente en [LICENSE](LICENSE) y en la pantalla de licencia del cliente Android.

Este fork es independiente y no implica aval del autor original. No se atribuye al mantenedor del fork la autoría de todo el cliente Android ni del servidor.

## Modificaciones del fork

Adaptación y mantenimiento: **Johan Mera (@merastarchaser)**. Adaptación Wear preparada en noviembre de 2026; documentación y publicación en diciembre de 2026. Los commits nuevos identifican los cambios frente a la base:

- Módulo `:wear`, enlace autónomo, navegación circular y cuatro pestañas.
- Reproductor con fondo completo y progreso ondulado, volumen por corona y menús individuales.
- Conservación offline por canción, descargas reanudables y carátulas persistentes optimizadas.
- Pruebas y fixtures, capturas reales de emulador, documentación, CI y gobernanza del fork.

Las modificaciones se distribuyen bajo la misma GPL-3.0. Al distribuir una APK, conserva los avisos y proporciona el código fuente correspondiente, licencia y archivos de compilación. Los releases incluyen un archivo fuente y un tag. No se publican tokens, claves de firma ni música privada.

## Diseño y recursos

El README original reconoce a [PixelPlayer](https://github.com/PixelPlayerHQ/PixelPlayer), de [theovilardo](https://github.com/theovilardo) y colaboradores, como inspiración de la tipografía, listas agrupadas, navegación flotante y colores por carátula del teléfono. Su edición libre es [PixelPlayerOSS](https://github.com/PixelPlayerHQ/PixelPlayerOSS). El proyecto original declara que implementó esos diseños con componentes propios, sin incorporar código de PixelPlayer; conservamos ese reconocimiento.

Para Wear se usaron referencias visuales del reproductor de Spotify para Wear OS y del reproductor multimedia de Wear OS 6. No se incluyen código, logos ni la captura de referencia como recursos de la app. No existe asociación con Spotify, Google ni OnePlus.

Las capturas Wear de `docs/wear-v2/` muestran la app real con carátulas, títulos y audio sintéticos del fixture. Las tres imágenes de teléfono enlazadas en la galería proceden del README original y están identificadas como tales. El nombre y logo heredados conservan su procedencia; este aviso no transfiere derechos marcarios. Las dependencias de terceros conservan sus respectivas licencias.

Referencias: [GPL v3](https://www.gnu.org/licenses/gpl-3.0.html), [README del commit base](https://github.com/henriquesebastiao/downtify-android/blob/b96261f11aed540aec471701fc8c086734549c25/README.md) y [LICENSE local](LICENSE).
