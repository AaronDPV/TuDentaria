# Manual de usuario de GitHub - TuDentaria SGOT

Ruta de gestión del repositorio para el equipo (@AaronDPV, @Kiyodave, @cjgc2005123, @Maurelio-11).

## 1. Preparación

```bash
git clone https://github.com/AaronDPV/TuDentaria.git
cd TuDentaria
git config user.name "Tu Nombre"
git config user.email "tu@correo.com"
```

## 2. Estrategia de ramas

| Rama | Uso | Protegida |
|---|---|---|
| `main` | Código estable; su push activa el CD | Sí |
| `develop` | Integración; recibe los PR de las features | Sí |
| `feature/*` | Una funcionalidad (ej. `feature/citas`) | No |
| `hotfix/*` | Parche urgente creado desde `main` | No |

Configurar protección: *Settings → Branches → Add rule*. Marcar *Require a pull request before merging* y *Require status checks to pass* (`build-and-test`).

## 3. Flujo de trabajo diario

```bash
git checkout develop
git pull origin develop
git checkout -b feature/citas
# ... cambios ...
git add .
git commit -m "feat(citas): validar fecha de reserva"
git push -u origin feature/citas
```

1. En GitHub: *Compare & pull request*, con base `develop`.
2. Escribir `closes #6` en la descripción para cerrar el issue al fusionar.
3. Esperar el check de CI en verde y solicitar revisión de un compañero.
4. Fusionar con *Merge pull request*.
5. Para producción: abrir un PR `develop → main`. Al fusionar se ejecuta el CD.

## 4. Conflictos de fusión

```bash
git checkout feature/citas
git merge develop            # aparece el conflicto
# editar el archivo y quitar <<<<<<< ======= >>>>>>>
git status
git add archivo.java
git commit
git push
```

## 5. Issues y Kanban

- *Issues → New issue*: título, descripción, responsable, etiquetas, hito (sprint).
- Tablero (*Projects*): `Backlog → To Do → In Progress → In Review → Done`.
- Un PR con `closes #N` mueve y cierra la tarjeta al fusionarse.

## 6. Reportar un incidente

1. *Issues → New issue → Reporte de Incidente - SGOT*.
2. Elegir módulo y severidad (S1 crítico a S4 bajo), describir y adjuntar evidencia.
3. El bot confirma la recepción (etiquetas `incidente` y `en-triage`).
4. Corregir en `hotfix/*` y fusionar a `main` y `develop`.
5. Verificar en producción y agregar la etiqueta `verificado`. El ticket se cierra solo.
6. Al cerrarse, el incidente queda registrado en `INCIDENTES.md`.

> Las etiquetas `incidente`, `en-triage` y `verificado` deben existir en el repositorio (*Issues → Labels*).

## 7. GitHub Actions

*Actions* lista las ejecuciones. Un check rojo se revisa abriendo el job y expandiendo el paso fallido. Para ejecutar el CD manualmente: *Actions → CD → Run workflow*.

| Workflow | Cuándo corre |
|---|---|
| CI | Push o PR a `develop` o `main` |
| CD | Push a `main` o manualmente |
| Gestión de incidentes | Issues abiertos, etiquetados o cerrados |

## 8. Secretos y entornos

- *Settings → Environments → New environment → `production`*. Se pueden agregar revisores obligatorios.
- *Settings → Secrets and variables → Actions → New secret*: `DEPLOY_HOOK_URL` (opcional).
- Si el secreto no existe, el CD simula el despliegue.
