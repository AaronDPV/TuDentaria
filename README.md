# 🦷 TuDentaria

> **TuDentaria (SGOT)** es un sistema web de gestión clínica odontológica desarrollado con Spring Boot 3.3.5 (Java 17), Thymeleaf, Spring Security y Docker.

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/AaronDPV/TuDentaria)

---

## 🚀 Características Principales

- **Autenticación y Seguridad:** Control de acceso mediante inicio de sesión y gestión de roles.
- **Diseño Responsive:** Interfaz moderna y adaptable a dispositivos móviles, tablets y computadoras de escritorio.
- **Panel de Administración:**
  - Control y gestión del personal médico (doctores).
  - Recepción y administración de solicitudes enviadas desde el formulario web.

---

## 🛠️ Tecnologías Utilizadas

- **Backend:** Java, Spring Boot (Spring MVC, Spring Data JPA, Spring Security)
- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5
- **Base de Datos:** MySQL / PostgreSQL
- **Control de Versiones:** Git

---

## 📋 Requisitos Previos

- **JDK 17** o superior
- **Maven** 3.8+
- **MySQL** / **PostgreSQL**
- Tu IDE de preferencia (IntelliJ IDEA, Eclipse, VS Code)

---

## ⚙️ Instalación y Configuración

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/AaronDPV/TuDentaria.git
   cd TuDentaria
   ```

2. **Despliegue Todo-en-Uno en la Nube:**
   - **Render (Web Service Docker + PostgreSQL gratuito en 1 clic):** haz clic en el botón **Deploy to Render** de arriba o revisa la [Guía de Despliegue](docs/despliegue/README.md).
   - **Railway (Docker + MySQL en un proyecto):** conecta el repositorio y añade un servicio MySQL en el mismo proyecto (`railway.json`).
   - **Docker Compose (App + MySQL 8.0):** ejecuta `docker compose up -d --build`.
