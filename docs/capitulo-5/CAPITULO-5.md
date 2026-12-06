# CAPÍTULO 5: GESTIÓN DE PROYECTOS

> Borrador para pegar en el Word. Los marcadores **[CAPTURA N]** indican dónde insertar la imagen. Ver la lista en `CAPTURAS.md`.

## 5.1 Despliegue del proyecto

El Sistema de Gestión Odontológica TuDentaria (SGOT) es una aplicación Spring Boot 3.3.5 (Java 17) con base de datos MySQL. Su despliegue se automatiza con GitHub Actions y se contenedoriza con Docker. Existen tres flujos de trabajo en `.github/workflows/`:

| Script | Archivo | Disparador | Propósito |
|---|---|---|---|
| CI | `ci.yml` | `push` y `pull_request` a `develop` y `main` | Compilar y ejecutar pruebas unitarias |
| CD | `cd.yml` | `push` a `main` y ejecución manual | Empaquetar el JAR, verificar la imagen Docker y desplegar |
| Gestión de incidentes | `gestion-incidentes.yml` | Eventos `issues` (`opened`, `labeled`, `closed`) | Triage, cierre automático y registro histórico |

### 5.1.1 Scripts en GitHub Actions (CD) para despliegue

#### Script CD: `.github/workflows/cd.yml`

```yaml
name: CD - Despliegue Continuo TuDentaria SGOT

on:
  push:
    branches:
      - main
  workflow_dispatch:

jobs:
  deploy:
    name: Build Docker & Deploy to Production
    runs-on: ubuntu-latest
    environment: production

    steps:
      - name: Checkout del código fuente
        uses: actions/checkout@v4

      - name: Configurar JDK 17 (Temurin)
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'

      - name: Otorgar permisos de ejecución a Maven Wrapper
        run: chmod +x mvnw

      - name: Empaquetar aplicación JAR (sin tests)
        run: ./mvnw clean package -DskipTests

      - name: Verificar construcción de imagen Docker
        run: docker build -t sgot-tudentaria:latest .

      - name: Desplegar en Producción (Webhook / Simulación)
        env:
          DEPLOY_HOOK_URL: ${{ secrets.DEPLOY_HOOK_URL }}
        run: |
          if [ -n "$DEPLOY_HOOK_URL" ]; then
            curl -X POST "$DEPLOY_HOOK_URL"
          else
            echo "Despliegue exitoso en producción: Imagen sgot-tudentaria:latest verificada y lista para lanzamiento."
          fi
```

**Funcionamiento paso a paso**

| Paso | Qué hace | Por qué |
|---|---|---|
| `environment: production` | Asocia el job al entorno protegido `production` | Permite exigir aprobación manual y aísla los secretos |
| `actions/checkout@v4` | Descarga el código | Base del build |
| `actions/setup-java@v4` | Instala Temurin 17 con caché de Maven | Reduce el tiempo de ejecución |
| `chmod +x mvnw` | Da permiso de ejecución al wrapper | Los runners Linux lo requieren |
| `mvnw clean package -DskipTests` | Genera `tudentaria-0.0.1-SNAPSHOT.jar` | Las pruebas ya se ejecutaron en CI |
| `docker build` | Construye la imagen multi-etapa del `Dockerfile` | Verifica que el artefacto es desplegable |
| Despliegue | Si existe el secreto `DEPLOY_HOOK_URL`, dispara el webhook con `curl`; si no, simula el despliegue | Permite conectar un proveedor cloud sin modificar el script |

**[CAPTURA 1]** Pestaña *Actions* con la ejecución de `CD` en verde.
**[CAPTURA 2]** Detalle del job `deploy` con todos los pasos expandidos.
**[CAPTURA 3]** *Settings → Environments → production* (reglas de protección y secretos).

#### Script CI: `.github/workflows/ci.yml`

```yaml
name: CI - Integración Continua TuDentaria SGOT

on:
  push:
    branches: [develop, main]
  pull_request:
    branches: [develop, main]

jobs:
  build-and-test:
    name: Build & Unit Tests (Spring Boot 3.3.5 / Java 17)
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'
      - run: chmod +x mvnw
      - name: Compilar y ejecutar pruebas unitarias
        env:
          SPRING_DATASOURCE_URL: jdbc:h2:mem:tudentaria_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
          SPRING_DATASOURCE_DRIVER_CLASS_NAME: org.h2.Driver
          SPRING_DATASOURCE_USERNAME: sa
          SPRING_DATASOURCE_PASSWORD: ""
          SPRING_JPA_DATABASE_PLATFORM: org.hibernate.dialect.H2Dialect
          SPRING_JPA_HIBERNATE_DDL_AUTO: create-drop
        run: ./mvnw clean test
```

Las pruebas usan una base H2 en memoria (modo MySQL), por lo que el pipeline no depende de un servidor MySQL externo. Si una prueba falla, el job termina en rojo y la integración queda bloqueada.

**[CAPTURA 4]** Ejecución de `CI` en verde, con el log del paso *Compilar y ejecutar pruebas* (`Tests run: 1, Failures: 0 ... BUILD SUCCESS`).
**[CAPTURA 5]** Un pull request con el check de CI aprobado.

#### Script de gestión de incidentes: `.github/workflows/gestion-incidentes.yml`

| Evento | Acción automática |
|---|---|
| Se abre un issue con la etiqueta `incidente` | Comenta la confirmación de recepción y la asignación al equipo de soporte |
| Se agrega la etiqueta `verificado` | Comenta "Incidente verificado en producción. Cerrando ticket automáticamente." y cierra el issue |
| Se cierra un issue | Agrega una fila `\| ID \| Fecha \| Título \| Cerrado \|` a `INCIDENTES.md` y hace commit con `stefanzweifel/git-auto-commit-action@v5` |

Los incidentes se reportan con el formulario `.github/ISSUE_TEMPLATE/incidente.yml`. Pide módulo afectado (4 opciones), severidad (S1 a S4), descripción y evidencia.

**[CAPTURA 6]** Formulario *New issue → Reporte de Incidente - SGOT*.
**[CAPTURA 7]** Issue con el comentario automático de recepción.
**[CAPTURA 8]** Issue cerrado con la etiqueta `verificado` y su comentario automático.
**[CAPTURA 9]** `INCIDENTES.md` con la fila agregada y el commit del bot.

### 5.1.2 Documentación de la ejecución (pantallas)

Flujo completo de evidencia:

1. Se trabaja en `feature/*` y se abre un pull request a `develop`. **[CAPTURA 10]**: se ejecuta CI.
2. Tras la revisión por pares, se fusiona a `develop`. **[CAPTURA 11]**.
3. Se abre un pull request de `develop` a `main`. Al fusionar, se activa CD. **[CAPTURA 12]**.
4. El job `deploy` termina y muestra el mensaje de despliegue exitoso o la llamada al webhook. **[CAPTURA 13]**.

### 5.1.3 Pantallas del software en funcionamiento

| Pantalla | Ruta | Captura |
|---|---|---|
| Página de inicio (landing) | `/` | **[CAPTURA 14]** |
| Servicios / Nosotros / Blog / Contacto | `/servicios`, `/nosotros`, `/blog`, `/contacto` | **[CAPTURA 15]** |
| Registro de usuario y formulario de reserva de cita | `/registro` y sección de citas | **[CAPTURA 16]** |
| Inicio de sesión | `/login` | **[CAPTURA 17]** |
| Panel de administración (dashboard) | `/admin/dashboard` | **[CAPTURA 18]** |
| Gestión de citas, doctores y usuarios | `/admin/citas`, `/admin/doctores`, `/admin/usuarios` | **[CAPTURA 19]** |
| Perfil de usuario | `/perfil` | **[CAPTURA 20]** |

> Verifica las rutas exactas contra los controladores antes de citarlas.

Para ejecutarlo localmente:

```bash
./mvnw spring-boot:run          # requiere MySQL (variables MYSQLHOST, MYSQLDATABASE, etc.)
# o con Docker:
docker build -t sgot-tudentaria:latest .
docker run -p 8080:8080 sgot-tudentaria:latest
```

## 5.2 Manual de usuario de GitHub

La carpeta con la ruta de gestión de GitHub está en el repositorio: **`docs/manual-github/`**. Contiene el [Manual de usuario de GitHub](../manual-github/README.md) con:

1. Clonar el repositorio y configurar Git.
2. Estrategia de ramas (GitFlow adaptado): `main`, `develop`, `feature/*`, `hotfix/*`.
3. Commits, push y pull requests con revisión por pares.
4. Resolución de conflictos de fusión.
5. Issues, etiquetas y tablero Kanban.
6. Reportar y seguir un incidente.
7. Ejecución y lectura de GitHub Actions (CI/CD).
8. Secretos y entornos.

## ANEXO (opcional): Manual de usuario del software

| Rol | Acciones |
|---|---|
| Paciente / visitante | Navegar la web, registrarse, iniciar sesión y reservar una cita |
| Administrador | Iniciar sesión, gestionar citas, doctores y usuarios |

Credencial inicial de administrador creada por `DataInitializer`: `admin@tudentaria.com`.

> **Seguridad:** la contraseña inicial está fija en el código. Cámbiala en producción y no la publiques en el documento.
