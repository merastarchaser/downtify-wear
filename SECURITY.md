# Seguridad

Este fork está en desarrollo. El CI comprueba calidad y funcionalidad; no equivale a una auditoría de seguridad ni a certificación de hardware.

Para una vulnerabilidad, usa **Security → Advisories → Report a vulnerability** del repositorio. No publiques tokens, credenciales, claves, bibliotecas privadas ni instrucciones con datos de tu servidor en un issue abierto. Si el reporte privado no está disponible, contacta al mantenedor por los medios públicos que indique su perfil de GitHub sin adjuntar secretos al primer mensaje.

No abras puertos del servidor a Internet para que la app funcione fuera de casa. La app puede usar HTTP para servidores de LAN; la confidencialidad del tráfico depende de la red o de HTTPS correctamente configurado. Las copias offline permiten salir sin conexión al servidor.

La APK wear.2 mantiene la firma local de desarrollo de wear.1 para actualizar sin borrar datos. No es una firma de Play Store ni un canal con garantía de producción. No publiques el keystore. Verifica el SHA-256 de la descarga frente al asset de checksums del release.

La información sobre un fallo que solo afecta a la base original debe coordinarse con su mantenedor; conserva la atribución y no presupongas que él mantiene este fork.
