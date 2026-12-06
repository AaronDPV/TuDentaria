# Guía de Despliegue Todo-en-Uno — TuDentaria SGOT

El proyecto está configurado para desplegar **aplicación web (Spring Boot 3.3.5 + Thymeleaf + Spring Security) y base de datos relacional dentro de una misma plataforma** sin configuraciones manuales complejas.

---

## Opción 1 (Recomendada y 100 % Gratuita): Render Blueprint (`render.yaml`)

En **Render** se despliegan juntos el contenedor Docker (`sgot-tudentaria`) y la base de datos gestionada (`tudentaria-db` en PostgreSQL) mediante el archivo `render.yaml` incluido en la raíz.

### Pasos (1 clic):
1. Inicia sesión en [https://dashboard.render.com](https://dashboard.render.com) con tu cuenta de GitHub (`@AaronDPV`).
2. Abre directamente este enlace de despliegue automático:
   👉 **`https://render.com/deploy?repo=https://github.com/AaronDPV/TuDentaria`**
   *(O en el panel de Render: **New + → Blueprint** y selecciona el repositorio `AaronDPV/TuDentaria`).*
3. Ingresa un nombre para el grupo (por ejemplo `tudentaria-sgot`) y haz clic en **Apply**.
4. Render aprovisionará automáticamente:
   - **`tudentaria-db`**: Base de datos PostgreSQL gratuita.
   - **`sgot-tudentaria`**: Aplicación Spring Boot en Docker conectada automáticamente a `tudentaria-db` (`SPRING_PROFILES_ACTIVE=postgres`), creando las tablas y el usuario administrador inicial (`admin@tudentaria.com` / `123456`).
5. **Conectar con tu pipeline CD de GitHub Actions (`cd.yml`)**:
   - En Render, entra al servicio `sgot-tudentaria` → **Settings → Deploy Hook** y copia la URL.
   - En GitHub (`AaronDPV/TuDentaria`), ve a **Settings → Environments → production → Add environment secret**:
     - Name: `DEPLOY_HOOK_URL`
     - Value: *(pega la URL del Deploy Hook de Render)*.
   - A partir de ese momento, cada fusión a `main` ejecutará el `curl -X POST "$DEPLOY_HOOK_URL"` en `cd.yml` actualizando producción automáticamente.

---

## Opción 2: Railway (`railway.json` — App + MySQL en un mismo proyecto)

1. Ingresa a [https://railway.app](https://railway.app) con tu cuenta de GitHub.
2. Haz clic en **New Project → Deploy from GitHub repo** y elige `AaronDPV/TuDentaria`.
3. En el mismo lienzo del proyecto haz clic en **+ New → Database → Add MySQL**.
4. En el servicio `TuDentaria` → **Variables**, haz clic en **Add Reference** e importa `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER` y `MYSQLPASSWORD` desde el servicio `MySQL`.
5. En **Settings → Networking → Generate Domain**, obtendrás la URL HTTPS pública lista para usar.

---

## Opción 3: Docker Compose o Contenedor Autónomo (`docker-compose.yml`)

- **Stack completo (App + MySQL 8.0)**:
  ```bash
  docker compose up -d --build
  ```
- **Modo autónomo en un único contenedor (con base H2 persistente integrada)**:
  ```bash
  docker build -t sgot-tudentaria:latest .
  docker run -d -p 8080:8080 -e SPRING_PROFILES_ACTIVE=h2 --name sgot-standalone sgot-tudentaria:latest
  ```
