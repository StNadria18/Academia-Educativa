# 🎓 Academia Educativa

Plataforma web integral para la gestión académica de una
institución educativa, desarrollada con Spring Boot, MySQL
y tecnologías modernas de desarrollo web.

El sistema permite centralizar la información académica
y facilitar la interacción entre estudiantes, docentes
y administradores.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-green)
![MySQL](https://img.shields.io/badge/MySQL-8.4-blue)
![Docker](https://img.shields.io/badge/Docker-2496ED)
![Render](https://img.shields.io/badge/Deploy-Render-purple)

## 🌐 Demostración en línea

🔗 [Acceder a Academia Educativa](https://academia-educativa.onrender.com/)

> La aplicación utiliza el plan gratuito de Render.
> La primera solicitud después de un periodo de
> inactividad puede tardar en cargar.

## 📌 Descripción del proyecto

Academia Educativa es una solución tecnológica orientada
a la digitalización y centralización de los procesos
académicos de una institución educativa.

Cuenta con una página institucional y un sistema interno
de gestión académica con autenticación y acceso
diferenciado según el rol del usuario.

## 🚀 Funcionalidades principales

### 👨‍🎓 Estudiante

- Consulta de cursos matriculados.
- Visualización de calificaciones.
- Consulta de asistencias e inasistencias.
- Acceso a materiales académicos.
- Consulta de horarios y evaluaciones.
- Comunicación con docentes.
- Visualización de comunicados.

### 👨‍🏫 Docente

- Gestión de cursos asignados.
- Registro de calificaciones.
- Control de asistencia.
- Publicación de materiales educativos.
- Consulta de horarios.
- Comunicación con estudiantes.

### 👨‍💻 Administrador

- Gestión de estudiantes y docentes.
- Administración de usuarios y roles.
- Asignación de cursos.
- Gestión de comunicados.
- Supervisión de información académica.

## 🛠️ Tecnologías utilizadas

| Categoría | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot |
| Frontend | HTML, CSS, JavaScript, Bootstrap |
| Motor de plantillas | Thymeleaf |
| Seguridad | Spring Security |
| Persistencia | Spring Data JPA, Hibernate |
| Base de datos | MySQL 8.4 |
| Gestión de dependencias | Maven |
| Contenedores | Docker |
| Alojamiento web | Render |
| Base de datos en la nube | Clever Cloud |
| Control de versiones | Git y GitHub |
| Entorno de desarrollo | Visual Studio Code |

## ☁️ Arquitectura del sistema

```mermaid
flowchart TD
    A[Usuarios] -->|HTTPS| B[Render]
    B --> C[Spring Boot - Docker]
    C -->|JDBC| D[(MySQL - Clever Cloud)]
    E[Visual Studio Code] --> F[GitHub]
    F -->|Auto Deploy| B
```

La aplicación se ejecuta en Render mediante Docker,
mientras que la información académica se almacena
en una base de datos MySQL alojada en Clever Cloud.

Esta arquitectura permite acceder al sistema sin
depender de un servidor local.

## 📸 Capturas del sistema

### Página institucional

![Página institucional](docs/images/inicio.png)

### Inicio de sesión

![Inicio de sesión](docs/images/login.png)

### Panel del estudiante

![Estudiante](docs/images/estudiante.png)

### Panel del docente

![Docente](docs/images/docente.png)

### Panel del administrador

![Administrador](docs/images/admin.png)

## 📂 Estructura general del proyecto

```text
Academia-Educativa/
├── src/
│   └── main/
│       ├── java/
│       └── resources/
│           ├── static/
│           ├── templates/
│           └── application.properties
├── docs/
│   └── images/
├── .gitignore
├── Dockerfile
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## ⚙️ Instalación y ejecución local

### Requisitos

- Java JDK 21.
- Git.
- MySQL local o remoto.
- Visual Studio Code o IntelliJ IDEA.

### 1. Clonar el repositorio

```bash
git clone https://github.com/StNadria18/Academia-Educativa.git
cd Academia-Educativa
```

### 2. Configurar las variables de entorno

Crear un archivo `.env` en la raíz del proyecto:

```env
DB_HOST=b96c8crutynrubtx6kpl-mysql.services.clever-cloud.com
DB_PORT=3306
DB_NAME=b96c8crutynrubtx6kpl
DB_USER=une8qljjkurjpi2y
DB_PASSWORD=xZ627W49EytFHHJooe0F

MAIL_USERNAME=AcademiaInstitucional2026@gmail.com
MAIL_PASSWORD=xzmjyswzdbnqeiez

PORT=8080
```

No compartir las credenciales ni subir el archivo
`.env` al repositorio.

### 3. Ejecutar la aplicación

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

### 4. Acceder al sistema

Abrir en el navegador:

http://localhost:8080

## 🐳 Ejecución con Docker

```bash
docker build -t academia-educativa .
docker run --env-file .env -p 8080:8080 academia-educativa
```

## 🔐 Seguridad

- Autenticación mediante Spring Security.
- Control de acceso basado en roles.
- Protección de credenciales con variables de entorno.
- Exclusión de archivos privados mediante .gitignore.
- Acceso HTTPS mediante Render.

## 📈 Futuras mejoras

- Almacenamiento persistente de materiales educativos.
- Optimización del rendimiento.
- Generación de reportes académicos.
- Implementación de pruebas automatizadas.
- Copias de seguridad periódicas.
- Ampliación de funcionalidades académicas.

## 👥 Equipo de desarrollo

- Fernando Adrián Quispe Seboya.
- María Esther Torres Castillo.
- Cielo Belén Cárdenas Lindo.
- Gian Pierre Paucar Iguabel.

## 🎓 Información académica

- Universidad: Universidad Tecnológica del Perú (UTP).
- Curso: Marcos de Desarrollo Web.
- Docente: Máximo Alberto Moreno Cueva.
- Año: 2026.
- País: Perú.

---

Desarrollado con Java y Spring Boot.
