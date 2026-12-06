# Lista de capturas para el Capítulo 5

| N° | Qué capturar | Cómo conseguirlo |
|---|---|---|
| 1 | CD en verde | Actions → CD (se ejecuta con el push a `main` o con *Run workflow*) |
| 2 | Job `deploy` expandido | Clic en la ejecución → job `deploy` |
| 3 | Entorno `production` | Settings → Environments |
| 4 | CI en verde con el log de pruebas | Actions → CI → job `build-and-test` |
| 5 | PR con check aprobado | Abrir un PR a `develop` |
| 6 | Formulario de incidente | Issues → New issue |
| 7 | Comentario automático de recepción | Crear un incidente de prueba |
| 8 | Cierre con `verificado` | Agregar la etiqueta al incidente |
| 9 | `INCIDENTES.md` actualizado | Tras el cierre, ver el commit del bot |
| 10-13 | Flujo feature → develop → main → CD | Hacerlo con un cambio pequeño real |
| 14-20 | Pantallas de la aplicación | Ejecutar localmente o abrir la URL desplegada |

## Requisitos previos
- Subir el repositorio a GitHub y crear la rama `develop`.
- Crear las etiquetas `incidente`, `en-triage` y `verificado`.
- Crear el entorno `production`.
- Ejecutar los flujos al menos una vez.
