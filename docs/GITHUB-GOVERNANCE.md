# Gobierno de main y excepción OWNER

Repositorio: [merastarchaser/downtify-wear](https://github.com/merastarchaser/downtify-wear). Propietario y CODEOWNER: `@merastarchaser`. La autoría original del software se documenta en [NOTICE.md](../NOTICE.md); CODEOWNERS indica quién revisa este fork, no quién escribió todo su código.

## Dos rulesets acumulativos

### Main: PR y CI obligatorios

Activo sobre `refs/heads/main`, **sin actores de bypass**, incluido el propietario:

- Todo cambio debe entrar por PR.
- Quality, Unit tests, Android build y Documentation deben pasar, asociados a GitHub Actions.
- La rama del PR debe estar al día con main.
- Conversaciones resueltas.
- Sin force push ni eliminación de main.

### Main: revisión OWNER

Activo sobre main:

- Una aprobación y revisión del CODEOWNER `@merastarchaser`.
- Invalidar aprobaciones al añadir cambios revisables.
- Bypass limitado al OWNER **solo por pull request**, para poder fusionar sus propios PR: GitHub no permite aprobar tu propio PR.

La excepción solo pertenece a la regla de revisión. La regla independiente de CI no admite bypass, por lo que ni el OWNER puede usar esta excepción para fusionar con checks fallidos o hacer push directo.

**Límite de GitHub:** el permiso de bypass por actor no distingue al autor del PR. El OWNER puede ejercerlo en un PR ajeno, pero solo ese propietario, no otro colaborador, tendría esa facultad. El uso previsto es sus propios PR; para los de terceros debe dejar una revisión Approve. GitHub conserva la acción de bypass en el PR/auditoría. Un administrador con capacidad de editar reglas siempre puede cambiarlas: esta configuración no pretende quitar al dueño la administración de su repositorio.

## Uso del OWNER

1. Abre tu PR hacia main y espera los cuatro checks.
2. Actualiza la rama si GitHub indica que está atrasada.
3. Resuelve conversaciones y revisa el diff.
4. En tu propio PR, usa la excepción de revisión y fusiona. No cambies ni desactives la regla de checks para hacerlo.

Para un PR ajeno, deja tu revisión Approve; otra persona no puede sustituir al CODEOWNER. Un nuevo push revisable exige revisar de nuevo.

## CI y releases

CI tiene permiso `contents: read`, sin secretos, acciones fijadas por commit y ejecución en PR/push a main. Formato/detekt, tests, compilación/lint Android y enlaces de documentación tienen nombres estables. La publicación se hace desde un tag revisado; las claves de firma se conservan fuera de Git. No hay un token de bypass de CI ni un bot que autoapruebe los PR del propietario.

## Comprobar las reglas

Las reglas se pueden ver en [Rules](https://github.com/merastarchaser/downtify-wear/rules). Sus definiciones reproducibles están en `docs/github/`. Para consultarlas con GitHub CLI:

```bash
gh api repos/merastarchaser/downtify-wear/rulesets
gh api repos/merastarchaser/downtify-wear/rules/branches/main
gh pr checks NUMERO_PR -R merastarchaser/downtify-wear --required
```

El alta inicial importa el historial original como main antes de activar las reglas; las modificaciones de la adaptación se integran mediante PR. Las reglas son ajustes de GitHub: tener sus JSON en el repositorio por sí solo no las activa. El resultado de su aplicación y del primer PR debe comprobarse en GitHub.

Referencias: [crear rulesets](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/creating-rulesets-for-a-repository) y [reglas disponibles](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/available-rules-for-rulesets).
