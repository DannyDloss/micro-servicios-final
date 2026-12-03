# Portal Universitario

Plataforma web universitaria basada en microservicios con Spring Boot, MySQL 8, frontend estático, geolocalización de aulas y asistente institucional con IA. El asistente no entrena modelos propios: usa una API compatible con OpenAI y, si no hay API key, responde con datos reales en modo local.

## Stack

- Java 17, Spring Boot 3.5 y Maven Wrapper.
- Spring Cloud Gateway, Spring JDBC y MySQL 8.
- Bootstrap, Leaflet y OpenStreetMap en el frontend.
- Docker Compose con siete contenedores: gateway, cinco servicios y MySQL.

## Arranque rápido

1. Crear el archivo de variables de entorno:

```powershell
Copy-Item .env.example .env
```

2. Editar `.env` y definir como mínimo `MYSQL_ROOT_PASSWORD`, `MYSQL_PASSWORD` y `JWT_SECRET`.

3. Compilar y levantar el stack:

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-24.0.1"
.\mvnw.cmd -DskipTests package
docker compose up -d --build
docker compose ps
```

4. Abrir el portal:

```text
http://localhost:8080/
```

Para apagar sin borrar datos: `docker compose down`. Para reiniciar la base desde cero: `docker compose down -v` y volver a levantar.

## Usuarios de prueba

Contraseña para todos: `password`.

- `admin`
- `estudiante1` a `estudiante10`

## Servicios y puertos

| Servicio | Puerto interno | Acceso desde el host |
|---|---:|---|
| api-gateway + frontend | 8080 | `http://localhost:8080` |
| auth-service | 8081 | Solo por gateway |
| academic-service | 8082 | Solo por gateway |
| campus-service | 8083 | Solo por gateway |
| announcement-service | 8084 | Solo por gateway |
| ai-assistant-service | 8085 | Solo por gateway |
| MySQL 8 | 3306 | `localhost:3306` |

Los Swagger se consultan por el gateway, por ejemplo:

```text
http://localhost:8080/api/auth/swagger-ui/index.html
http://localhost:8080/api/academic/swagger-ui/index.html
```

## Funciones principales

- Login con JWT HS256, roles `ADMIN` y `ESTUDIANTE` y contraseñas BCrypt.
- Estudiantes: notas e inscripciones propias, anuncios vigentes, mapa y asistente.
- Administración: anuncios con control de vigencia, aulas, base de conocimiento, perfiles de estudiante y retiro de materias.
- Alta de perfil: crea ficha académica y acceso al portal en una sola operación; si el usuario ya existe, revierte la ficha.
- Retiro de materia: cambia el estado a `RETIRADA` sin eliminar la inscripción ni sus notas.
- Asistente: detecta intención, consulta servicios internos o base de conocimiento y responde solo con el contexto recuperado.

## Verificación

```powershell
node --check api-gateway\src\main\resources\static\app.js
```

La verificación funcional se realizó con Edge headless y CDP sobre `http://localhost:8080/`. Resultado: suite base de 19 pasos y suite de administración de 12 pasos, sin errores de consola ni respuestas HTTP de error. La evidencia y el estado detallado están en `docs/estado-reinicio.md`.

## Documentación

- `docs/analisis-de-requisitos.md`: alcance, requisitos, casos de uso e historias.
- `docs/arquitectura.md`: componentes, puertos, rutas y comunicación.
- `docs/documentacion-tecnica-detallada.md`: contratos de API, clases, seguridad y configuración.
- `docs/modelo-datos.md`: esquemas, tablas y stored procedures.
- `docs/experiencia-de-usuario.md`: recorridos, mensajes y criterios de aceptación.
- `docs/estado-reinicio.md`: compilación, incidencias y evidencia de verificación.
- `docs/guion-video.md`: guion de presentación.
