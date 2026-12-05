# Microservicios del Huerto Escolar

Dos microservicios en Spring Boot 3.5 (Java 21), cada uno con su propia base de datos MySQL (XAMPP) creada por Flyway.

| Microservicio | Carpeta | Puerto | Base de datos | Qué maneja |
|---|---|---|---|---|
| ms-huerto | `ms-huerto/` | 8080 | `huerto_db` | Sectores, cultivos, tareas (entrega y revisión) y problemas |
| ms-usuarios | `ms-usuarios/` | 8081 | `usuarios_db` | Cuentas, 4 roles, login, registro, recuperación de contraseña y perfil |

## Cómo levantarlos

1. En XAMPP, **Start** en **MySQL** (Apache no hace falta).
2. Abrir esta carpeta (`backend`) en IntelliJ: el `pom.xml` agrupa los dos proyectos.
3. Ejecutar `HuertoApiApplication` (ms-huerto) y `UsuariosApplication` (ms-usuarios).

La primera vez cada base se crea sola (`createDatabaseIfNotExist=true`) y Flyway ejecuta los scripts de `src/main/resources/db/migration`.

- Documentación: http://localhost:8080/swagger-ui.html y http://localhost:8081/swagger-ui.html
- Desde el emulador de Android: `http://10.0.2.2:8080/` y `http://10.0.2.2:8081/`

Para cambiar un puerto: `server.port` en `src/main/resources/application.properties` del microservicio
y la misma dirección en la app (`app/src/main/java/cl/duoc/fotomotion/data/remote/ConfiguracionApi.kt`).

## Cuentas de demostración (ms-usuarios)

| Rol | Correo | Contraseña |
|---|---|---|
| ADMINISTRADOR | admin@huerto.cl | Admin2026 |
| DOCENTE | docente@huerto.cl | Docente2026 |
| ALUMNO | mateo@huerto.cl / sofia@huerto.cl / diego@huerto.cl | Mateo2026 / Sofia2026 / Diego2026 |
| ENCARGADO | mantencion@huerto.cl | Mantencion2026 |

En la base solo se guarda el hash PBKDF2 y la sal de cada contraseña.

**Recuperación de contraseña:** `POST /api/v1/usuarios/recuperacion` genera un código de 6 dígitos que vence en 15 minutos.
Como el proyecto no tiene servidor de correo, el código también se devuelve en `codigoDemo` para poder probarlo.

## Errores

Ambos microservicios responden los errores igual: `{"status": 409, "mensaje": "..."}`. La app muestra ese mensaje.

## Pruebas

`mvn test` en esta carpeta (o clic derecho en `src/test/java` de cada microservicio → Run tests). No necesitan XAMPP:

- `*ServiceTest`: pruebas unitarias de las reglas con Mockito.
- `*IntegracionTest`: levantan el microservicio con H2 en memoria, ejecutan Flyway y llaman a los endpoints.
