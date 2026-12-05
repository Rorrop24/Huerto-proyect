# Huerto Escolar

Aplicación móvil Android para organizar el huerto escolar de un colegio: sectores, cultivos, tareas con evidencia fotográfica, revisión del docente, reporte de problemas y clima del lugar. Funciona con **dos microservicios propios en Spring Boot** (MySQL) y guarda una **copia local con Room** para seguir mostrando los datos sin conexión.

## Integrantes

| Nombre | Usuario GitHub |
|---|---|
| José Quezada | XxXCamilongoXxX |
| Rodrigo Catalán | Rorrop24 |

## Funcionalidades

- **Cuentas:** inicio de sesión, registro de estudiantes, recuperación de contraseña con código de 6 dígitos y modificación de perfil (nombre, correo y contraseña). Las contraseñas se guardan solo como hash PBKDF2.
- **4 roles con privilegios distintos** (hechos con herencia y polimorfismo, ver `domain/model/PerfilUsuario.kt`):

| Rol | Qué puede hacer |
|---|---|
| Administrador | Todo lo del docente + ver cuentas, cambiar roles y eliminar usuarios |
| Docente | Crear/editar/borrar sectores, cultivos y tareas; asignar tareas; aprobar o rechazar entregas; atender problemas |
| Estudiante | Ver solo sus tareas, entregarlas con foto y comentario, reportar problemas |
| Encargado de mantenimiento | Cambiar el estado de los sectores, atender problemas y ver las tareas de mantenimiento |

- **Sectores, cultivos, tareas y problemas:** CRUD completo contra el microservicio `ms-huerto`, con reglas de negocio (no borrar un sector con cultivos, no asignar a un sector fuera de uso, solo el estudiante asignado entrega, etc.).
- **Recordatorios:** tareas atrasadas, entregas por revisar, riegos y cosechas próximas.
- **Clima real:** API externa Open-Meteo según la ubicación GPS, con un consejo de riego.
- **Formularios validados** con mensaje e ícono por campo, animaciones (formularios que aparecen, mensajes de error, cambios de estado, barra de humedad, transiciones entre pantallas).

### Recursos nativos

| Recurso | Para qué | Dónde |
|---|---|---|
| Cámara (y galería) | Foto de evidencia al entregar una tarea o reportar un problema | `ui/components/AdjuntarFoto.kt` |
| Ubicación (GPS / red) | Pedir el clima del lugar donde está el huerto | `ui/ubicacion/UbicacionDispositivo.kt` |

Ambos piden permiso en tiempo de ejecución y, si se rechaza, la app sigue funcionando (galería / ubicación por defecto).

### Almacenamiento local y externo

| | Dónde | Qué guarda | Por qué |
|---|---|---|---|
| **Externo** | MySQL de los microservicios (`huerto_db`, `usuarios_db`) | Todo: es la fuente oficial, compartida por todos los usuarios | Que el docente vea lo que entrega el estudiante desde otro teléfono |
| **Local** | Room en el teléfono (`huerto_db.db`) | Copia de lo último recibido + cuentas con hash de contraseña | Ver los datos y entrar aunque no haya conexión |

Cada escritura va primero al servidor; si responde bien, su respuesta se guarda en Room. Al abrir la app, al iniciar sesión o con el botón **Actualizar** (⟳) se vuelve a pedir todo al servidor.

## Arquitectura

MVVM con separación por capas (`app/src/main/java/cl/duoc/fotomotion/`):

```
data/
  local/        Room: BaseDatosHuerto, HuertoDao, ConvertidoresHuerto
  remote/       Retrofit: HuertoApi, UsuariosApi, ClimaApi, DTO, mapeadores, ConfiguracionApi (URLs y puertos)
  repository/   RepositorioHuerto, RepositorioCuentas, RepositorioClima (deciden servidor + copia local)
domain/
  model/        Entidades, enums, PerfilUsuario (roles), Clima
  validation/   Validadores de cada formulario
  error/        ErrorHuerto, SinConexion, RechazoServidor (excepciones propias)
  seguridad/    CifradorContrasenas (PBKDF2)
  alertas/      GeneradorAlertas
ui/
  <pantalla>/   Pantalla + ViewModel + UiState (+ Formulario/Tarjeta)
  navigation/   RecorridoHuerto, RutasHuerto, BarrasHuerto
  components/   Campos, selectores, mensajes, etiquetas
  theme/        Color, Type, Theme
```

Más detalle de "qué archivo abrir para cada cosa" en [`MAPA_DEL_CODIGO.md`](MAPA_DEL_CODIGO.md).

## Endpoints

### Propios — `ms-huerto` (puerto 8080, base `huerto_db`)

| Método | Ruta | Uso en la app |
|---|---|---|
| GET / POST | `/api/v1/sectores` | Listar / crear sectores |
| PUT / DELETE | `/api/v1/sectores/{id}` | Editar / borrar sector |
| GET / POST | `/api/v1/cultivos` | Listar / crear cultivos |
| PUT / DELETE | `/api/v1/cultivos/{id}` | Editar / borrar cultivo |
| GET / POST | `/api/v1/tareas` | Listar / crear tareas |
| PUT / DELETE | `/api/v1/tareas/{id}` | Editar / borrar tarea |
| PUT | `/api/v1/tareas/{id}/entrega` | El estudiante entrega foto y comentario |
| PUT | `/api/v1/tareas/{id}/revision` | El docente aprueba o rechaza |
| GET / POST | `/api/v1/problemas` | Listar / reportar problemas |
| PUT | `/api/v1/problemas/{id}/seguimiento` | Cambiar estado y comentar un problema |

### Propios — `ms-usuarios` (puerto 8081, base `usuarios_db`)

| Método | Ruta | Uso en la app |
|---|---|---|
| POST | `/api/v1/usuarios/login` | Iniciar sesión |
| POST | `/api/v1/usuarios/registro` | Crear cuenta de estudiante |
| POST | `/api/v1/usuarios/recuperacion` | Pedir código para recuperar la contraseña |
| POST | `/api/v1/usuarios/recuperacion/confirmar` | Cambiar la contraseña con el código |
| PUT | `/api/v1/usuarios/{id}/perfil` | Modificar nombre y correo |
| PUT | `/api/v1/usuarios/{id}/contrasena` | Cambiar contraseña |
| GET | `/api/v1/usuarios` (`?rol=ALUMNO`) | Listar cuentas (administración y asignación de tareas) |
| PUT | `/api/v1/usuarios/{id}/rol` | Cambiar rol (administrador) |
| DELETE | `/api/v1/usuarios/{id}` | Eliminar cuenta (administrador) |

Documentación interactiva: http://localhost:8080/swagger-ui.html y http://localhost:8081/swagger-ui.html

### Externo

| API | Endpoint | Uso |
|---|---|---|
| [Open-Meteo](https://open-meteo.com) (pública, sin clave) | `GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=...` | Clima actual en la pantalla "Clima y lecturas" |

## Cómo ejecutar

### 1. Base de datos
Abrir XAMPP y presionar **Start** en **MySQL** (usuario `root`, sin contraseña). Apache no es necesario.

### 2. Microservicios
Abrir la carpeta `backend` en IntelliJ (aparecen `ms-huerto` y `ms-usuarios`) y ejecutar:

- `ms-huerto/src/main/java/cl/duoc/huerto/api/HuertoApiApplication.java` (puerto 8080)
- `ms-usuarios/src/main/java/cl/duoc/huerto/usuarios/UsuariosApplication.java` (puerto 8081)

Flyway crea las bases, las tablas y los datos de demostración la primera vez.

### 3. App
Abrir la carpeta raíz en Android Studio, sincronizar Gradle y ejecutar `app` en un emulador (Android 8.0 o superior).

- Desde el emulador, el PC es `10.0.2.2`. Si cambias un puerto del backend (`server.port`), cámbialo también en `app/src/main/java/cl/duoc/fotomotion/data/remote/ConfiguracionApi.kt`.
- En un teléfono real, reemplaza `10.0.2.2` por la IP del PC (mismo WiFi).

### Cuentas de demostración

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@huerto.cl | Admin2026 |
| Docente | docente@huerto.cl | Docente2026 |
| Estudiante | mateo@huerto.cl | Mateo2026 |
| Estudiante | sofia@huerto.cl | Sofia2026 |
| Estudiante | diego@huerto.cl | Diego2026 |
| Encargado de mantenimiento | mantencion@huerto.cl | Mantencion2026 |

## APK firmado

- Almacén de claves: **`app/huerto-escolar.jks`** (alias `huerto-escolar`). La configuración de firma está en `app/build.gradle.kts` (`signingConfigs`).
- Generar: `.\gradlew.bat :app:assembleRelease`
- APK firmado: **`apk/HuertoEscolar-v2.0.apk`** (copia de `app/build/outputs/apk/release/app-release.apk`).

## Pruebas

| Qué | Dónde | Cómo |
|---|---|---|
| Unitarias de la app (JUnit 4 + corrutinas) | `app/src/test/` | `.\gradlew.bat :app:testDebugUnitTest` |
| Cobertura (Kover, ≥ 80 %) | — | `.\gradlew.bat :app:koverHtmlReport` → `app/build/reports/kover/html/index.html` |
| Instrumentadas (emulador) | `app/src/androidTest/` | `.\gradlew.bat connectedDebugAndroidTest` (con los microservicios encendidos) |
| Microservicios (JUnit 5 + Mockito + H2) | `backend/*/src/test/` | `mvn test` en la carpeta `backend` |

Las pruebas unitarias cubren ViewModels, repositorios, validadores, roles, mapeadores y reglas de negocio. Usan un DAO y servidores falsos en memoria (`app/src/test/.../prueba/`), así no necesitan emulador ni backend.

## Trabajo colaborativo

- Repositorio: https://github.com/Rorrop24/Huerto-proyect (historial de commits por integrante).
- Planificación en Trello: _(agregar enlace)_.
