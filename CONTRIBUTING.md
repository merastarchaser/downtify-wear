# Contribuir

Este fork adapta [Downtify Android](https://github.com/henriquesebastiao/downtify-android) a Wear OS. Conserva los créditos y GPL-3.0 de [NOTICE.md](NOTICE.md) y [LICENSE](LICENSE). Al contribuir, tus cambios se distribuyen bajo esa misma licencia.

## Flujo

1. Haz un fork o crea una rama de trabajo, por ejemplo `feature/nombre` o `fix/nombre`; no trabajes directamente sobre main.
2. Realiza el cambio con su documentación y pruebas pertinentes. Verifica ambos clientes si modificas módulos compartidos.
3. Ejecuta los comandos de [DEVELOPMENT.md](docs/DEVELOPMENT.md). Evita cambios de formato ajenos a tu trabajo.
4. Abre un PR a main con problema, resultado, capturas si cambia la UI y validación realizada.
5. Espera Quality, Unit tests, Android build y Documentation, y la revisión de `@merastarchaser`.

Las aprobaciones se invalidan al subir nuevos cambios revisables. Deben resolverse las conversaciones. No se permite push directo, force push ni borrar main. La excepción del OWNER permite fusionar sus propios PR después de pasar el CI; no elimina los checks. Consulta los detalles y límites nativos de GitHub en [GITHUB-GOVERNANCE.md](docs/GITHUB-GOVERNANCE.md).

Los PR de forks ejecutan CI sin secretos y con permiso de lectura. No se ejecuta código de un PR con `pull_request_target`. El flujo heredado que enviaba issues al proyecto personal del autor original se retiró de este fork.

## Información útil en un reporte

Versión de APK, modelo/revisión de Wear OS, versión del servidor, pasos para reproducir, online/offline y resultado esperado/real. Oculta IP públicas, tokens, credenciales y datos personales de logs o capturas. Usa el canal de [SECURITY.md](SECURITY.md) para vulnerabilidades.
