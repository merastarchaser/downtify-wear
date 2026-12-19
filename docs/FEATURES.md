# Funciones de Wear OS y Android

Dos clientes del mismo servidor: `:wear` añade la adaptación de reloj; `:app` conserva el teléfono del [proyecto original](https://github.com/henriquesebastiao/downtify-android). Las operaciones online dependen de la versión del servidor y los permisos de la cuenta.

## Wear: navegación y biblioteca

| Función | Dónde y cómo usarla | Sin acceso al servidor |
| --- | --- | --- |
| Home: playlists | Fila con carátula, número de canciones y ⋮; toca para abrir su contenido | El catálogo online se oculta |
| Home: canciones sueltas | Bajo las playlists: canciones de la biblioteca del servidor que no pertenecen a una playlist normal. Me gusta no las oculta | Se ocultan en Home; las copias siguen en Library/Downloads |
| Search | Escribe título, artista, álbum o enlace compatible; confirma desde el teclado nativo | Coincidencias locales sincronizadas; catálogo remoto requiere servidor |
| Library | Canciones, álbumes, artistas, playlists y Me gusta; filtro Solo descargado activo por defecto | Metadatos sincronizados y audio completo guardado |
| Colecciones | Abre álbum, artista o playlist para ver sus pistas, reproducir y conservar | Se pueden escuchar las copias completas |
| Menú individual | ⋮ a la derecha de una canción en Home, Search o Library; acciones en otra pantalla, sin segunda tarjeta | Reproducción/almacenamiento local; Me gusta y similares requieren servidor |
| Favoritos | Me gusta en canciones; favorito de playlist si el servidor lo soporta | Consulta sincronizada; cambios requieren servidor |
| Gestos | Desliza entre Home/Search/Library/Downloads; gesto lateral o Atrás para volver | Disponible |

## Wear: descargas offline

| Función | Comportamiento |
| --- | --- |
| Descargar una canción | ⋮ → Descargar canción; conserva una sola pista sin exigir su álbum o playlist |
| Search → servidor → reloj | Si falta en el servidor, guarda la solicitud, espera a que se prepare y aparezca en la biblioteca, y después copia la canción al reloj |
| Solicitudes pendientes | Downloads muestra preparación/espera/error. ⋮ permite cancelar la solicitud local o reintentar; cancelar no revierte una tarea ya aceptada por el servidor |
| Colecciones | Library → álbum/playlist/Me gusta → Guardar en el reloj |
| Una copia por canción | Dos playlists y una conservación individual comparten archivo. Quitar una no lo borra si otra lo conserva |
| Progreso y reintento | Archivos completos frente a pendientes, descarga reanudable y reintento; pendiente no significa listo para salir |
| Prioridad local | El audio local completo se elige antes del streaming, incluso con Wi-Fi |
| Cola offline | Solo descargado excluye archivos pendientes y conserva el orden de la colección |
| Espacio | Home → Ajustes → límite de descargas; reducirlo puede retirar copias que excedan el límite |
| Red | La política de red sin coste puede esperar en Wi-Fi marcado como medido |
| Carátulas | Petición de 600 px, copia persistente máxima de 480 px, miniaturas con decodificación limitada y caché RAM de 8 MiB |
| Calidad | Audio original, sin transcodificación añadida para el reloj; códecs según hardware |
| Reinicio/actualización | Conserva asociación, biblioteca y solicitudes; `adb install -r` con la misma firma mantiene los datos |

Antes de salir, espera archivos completos, conecta auriculares directamente al reloj y prueba con Wi-Fi apagado. No cierres sesión para entrar en modo offline. Eliminar del servidor, quitar una conservación o reducir el límite puede retirar copias tras sincronizar si ninguna otra conservación las necesita.

## Wear: reproductor

| Control | Funcionamiento |
| --- | --- |
| Play/Pausa, anterior/siguiente | Botones grandes sobre carátula a pantalla completa |
| Progreso ondulado | Rodea Play/Pausa, refleja el avance y se anima mientras reproduce; no permite buscar arrastrando el contorno |
| Corona | Cambia volumen dentro del reproductor o Volumen, si el fabricante proporciona eventos Android compatibles |
| Volumen táctil | Botón inferior Volumen; + encima de la barra vertical y − debajo |
| Cola | Botón inferior izquierdo; lista y selección de una entrada |
| Opciones | Botón inferior ⋮; tiempo, −10 s, +30 s, aleatorio, repetición, Me gusta y cola |
| Segundo plano | Servicio Media3 y sesión del sistema; vuelve desde controles multimedia o abriendo Downtify |
| Auriculares | Vinculación directa al reloj; controles de medios mediante la sesión del sistema |

## Wear: servicios online y ajustes

- **Enlace autónomo:** dirección del servidor, cuenta/contraseña o código de ocho caracteres; mismo contrato del Android original y dispositivo independiente. No incluye cámara/QR.
- **Descubrir y similares:** recomendaciones y resultados relacionados del servidor.
- **Enlaces y álbumes remotos:** resolución y solicitudes al servidor. La conservación automática individual es para canciones; guarda las colecciones desde Library cuando estén listas.
- **Podcasts:** programas/episodios, streaming y progreso heredados. Descargar en el servidor no crea una copia offline en el reloj.
- **Papelera:** visible online para cuentas con capacidad de administración; confirma una modificación del servidor. Es distinta de Quitar descarga local.
- **Ajustes:** sincronización/reintento, espacio, políticas y reproducción expuestas por Wear. No se reasignan botones reservados por el sistema.
- **Letras:** omitidas; la interfaz Wear no las consulta ni descarga.

## Teléfono: funciones heredadas

Consulta [el manual Android](PHONE-ES.md), la [galería](SCREENSHOTS.md) y el README original conservado al final del README principal.

| Área | Funciones |
| --- | --- |
| Conexión | Descubrimiento local, dirección manual, cuenta, código y escáner QR |
| Biblioteca | Canciones, artistas, álbumes, playlists, Me gusta y sincronización |
| Search y Discover | Catálogo remoto, enlaces, solicitudes, recomendaciones, previsualizaciones y similares según servidor |
| Reproductor | Media3, cola, aleatorio, repetición, búsqueda temporal, normalización, letras y colores de carátula |
| Downloads | Conservación local de colecciones, progreso, límites y red; comparte infraestructura de descarga del fork |
| Podcasts | Programas, episodios, velocidad y progreso; no se promete offline de episodios |
| Android Auto | Biblioteca multimedia y controles; configura primero el teléfono y la instalación de APK externas |
| Administración | Papelera/restauración para cuentas con capacidades de administración |
| Apariencia | Sistema/claro/oscuro, color dinámico opcional, negro OLED, fuentes y navegación flotante |
| Idiomas | Búlgaro, inglés, francés, griego, húngaro, portugués de Brasil, español y turco; Wear tiene textos propios principalmente en español |

El nuevo menú individual y el diseño ondulado de este fork son de Wear, no un rediseño del teléfono. Las capturas de teléfono son del proyecto original. La aceptación completa en un teléfono físico no se repitió para este release Wear.

## Límites

Wear OS 3+, `minSdk 30`, `targetSdk 36`. Objetivo OPWWE261; verificado con fixture en emulador Wear OS 6. Corona del fabricante, Bluetooth, batería y pantalla apagada deben probarse en hardware. Fuera de la red del servidor, solo se puede garantizar acceso al audio que terminó de copiarse. No se incluyen letras, QR, Android Auto ni personalización visual de teléfono en Wear.

[Verificación](WEAR-V2-VALIDATION.md) · [Servidor](server-requirements.md) · [Android Auto](android-auto.md) · [Instalación Wear](WEAR-OS-ES.md)
