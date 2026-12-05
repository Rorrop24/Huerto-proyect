# Mapa del código — Huerto Escolar

Todo el código de la app está en `app/src/main/java/cl/duoc/fotomotion/`.
Las rutas de abajo parten desde ahí.

## Cómo está ordenado

```
data/        → de dónde vienen y dónde se guardan los datos
  local/       Room: BaseDatosHuerto (la base), HuertoDao (las consultas SQL), ConvertidoresHuerto (enum ↔ texto)
  remote/      Retrofit: HuertoApi, UsuariosApi, ClimaApi (endpoints), dto/ (JSON), MapeadoresApi (DTO ↔ modelo),
               ConfiguracionApi (URLs y PUERTOS), ClienteRetrofit, LlamadaRemota (errores de red)
  repository/  RepositorioHuerto, RepositorioCuentas, RepositorioClima: primero el servidor, después la copia en Room
domain/      → reglas del negocio, sin nada de pantallas
  model/       Sector, Cultivo, Tarea, Problema, Usuario, Cuenta, PerfilUsuario (roles), Clima, LecturaSensor, Alerta + enum
  error/       ErrorHuerto, SinConexion, RechazoServidor (excepciones propias)
  validation/  un Validador por formulario + ValidacionesHuerto (reglas comunes)
  seguridad/   CifradorContrasenas (hash de contraseñas)
  alertas/     GeneradorAlertas (recordatorios)
ui/          → lo que se ve
  navigation/  RecorridoHuerto (arma la app), RutasHuerto (nombres de rutas), BarrasHuerto (barra superior e inferior)
  components/  piezas reutilizables (campos, selectores, mensajes, etiquetas de estado, foto)
  theme/       Color.kt, Type.kt, Theme.kt
  <módulo>/    cada pantalla tiene: Pantalla, ViewModel, UiState, y sus Formulario/Tarjeta
```

Cada módulo de `ui/` sigue el mismo patrón. Por ejemplo, para **tareas**:

| Archivo | Qué hace |
|---|---|
| `ui/tareas/PantallaTareas.kt` | La pantalla: lista de tareas y qué formulario se muestra |
| `ui/tareas/FormularioTarea.kt` | Formulario del docente para crear/editar y asignar |
| `ui/tareas/FormularioEntrega.kt` | Formulario del estudiante para entregar con foto y comentario |
| `ui/tareas/TarjetaTarea.kt` | La tarjeta de cada tarea (aprobar, rechazar, editar, borrar) |
| `ui/tareas/TareasUiState.kt` | Todos los datos que muestra la pantalla |
| `ui/tareas/TareasViewModel.kt` | Las acciones: guardar, entregar, revisar, borrar |
| `domain/validation/ValidadorTareas.kt` | Las reglas que debe cumplir una tarea o una entrega |
| `domain/model/Tarea.kt` | La tabla `tareas`, los enum `TipoTarea` y `EstadoTarea` |

En las pantallas siempre se usan los mismos nombres: `viewModel` es el ViewModel de la pantalla y `uiState` su estado.
En los ViewModel, `_uiState` es el estado que se modifica y `uiState` el que lee la pantalla.

## Si te piden… abre aquí

### Inicio de sesión y cuentas
| Te piden | Archivo | Función / parte |
|---|---|---|
| Dónde se inicia sesión | `ui/acceso/AccesoViewModel.kt` | `ingresar()` |
| Dónde se registra un usuario | `ui/acceso/AccesoViewModel.kt` | `registrarse()` |
| Dónde se cierra sesión | `ui/navigation/RecorridoHuerto.kt` | `alSalir` → `accesoViewModel.salirDeCuenta()` |
| Cómo se comprueba la contraseña | `data/repository/RepositorioCuentas.kt` | `ingresar()` |
| Que no se repita el correo | `data/repository/RepositorioCuentas.kt` | `registrarEstudiante()` |
| Que la contraseña no esté en texto plano | `domain/seguridad/CifradorContrasenas.kt` | `cifrar()`, `verificar()` |
| Las 6 cuentas de prueba (una por rol) | `domain/model/CuentasDemo.kt` | `lista` |
| Recuperar la contraseña | `ui/acceso/AccesoViewModel.kt` | `solicitarCodigo()`, `restablecerContrasena()` |
| Modificar el perfil | `ui/perfil/PerfilViewModel.kt` | `guardarPerfil()`, `cambiarContrasena()` |
| Administrar usuarios (roles, eliminar) | `ui/usuarios/UsuariosViewModel.kt` | `cambiarRol()`, `eliminarUsuario()` |
| Entrar sin conexión | `data/repository/RepositorioCuentas.kt` | `ingresarSinConexion()` |
| Dónde se crean en la base | `data/local/BaseDatosHuerto.kt` | `sembrarCuentasDemo()` |
| Validación de correo y contraseña | `domain/validation/ValidadorAcceso.kt` | `validarIngreso()`, `validarRegistro()` |
| Los 4 roles | `domain/model/Cuenta.kt` | `enum class TipoCuenta` |
| Qué puede hacer cada rol (herencia y polimorfismo) | `domain/model/PerfilUsuario.kt` | `PerfilUsuario` y sus subclases |

### Backend, conexión y API externa
| Te piden | Archivo | Función / parte |
|---|---|---|
| Cambiar el puerto o la IP del backend | `data/remote/ConfiguracionApi.kt` | `URL_HUERTO`, `URL_USUARIOS` |
| Los endpoints que usa la app | `data/remote/HuertoApi.kt`, `UsuariosApi.kt` | `@GET`, `@POST`, `@PUT`, `@DELETE` |
| Dónde se crea Retrofit | `data/remote/ClienteRetrofit.kt` | `crear()` |
| Qué pasa si el backend está apagado | `data/remote/LlamadaRemota.kt` | `llamarServidor()` → `SinConexion` |
| Local vs. externo | `data/repository/RepositorioHuerto.kt` | `registrarSector()`, `sincronizarSectores()` |
| Botón Actualizar (⟳) | `ui/navigation/BarrasHuerto.kt` | `alActualizar` |
| API externa (clima) | `data/remote/ClimaApi.kt`, `data/repository/RepositorioClima.kt` | `climaActual()` |
| Ubicación GPS (recurso nativo) | `ui/ubicacion/UbicacionDispositivo.kt` | `obtener()` |
| Pantalla del clima | `ui/lecturas/PantallaLecturas.kt`, `TarjetaClima.kt` | `pedirClima` |
| Microservicio del huerto | `backend/ms-huerto/` | `controller/`, `service/` |
| Microservicio de usuarios | `backend/ms-usuarios/` | `UsuarioController`, `UsuarioService` |
| Firma del APK | `app/build.gradle.kts` + `app/huerto-escolar.jks` | `signingConfigs` |

### Sectores, cultivos y tareas
| Te piden | Archivo | Función / parte |
|---|---|---|
| Crear o editar un sector | `ui/sectores/SectoresViewModel.kt` | `guardarSector()`, `editarSector()` |
| Borrar un sector | `ui/sectores/SectoresViewModel.kt` | `eliminarSector()` |
| Crear o editar un cultivo | `ui/cultivos/CultivosViewModel.kt` | `guardarCultivo()`, `editarCultivo()` |
| Crear una tarea y asignarla | `ui/tareas/TareasViewModel.kt` | `guardarTarea()`, `elegirEstudiante()` |
| Que el estudiante vea solo sus tareas | `domain/model/Tarea.kt` | `visiblesPara()` |
| Entregar una tarea con foto | `ui/tareas/TareasViewModel.kt` | `entregarTarea()` |
| Aprobar o rechazar la evidencia | `ui/tareas/TareasViewModel.kt` | `revisarEntrega()` |
| Tomar o elegir la foto | `ui/components/AdjuntarFoto.kt` | `AdjuntarFoto()` |
| Reportar un problema | `ui/problemas/ProblemasViewModel.kt` | `reportarProblema()` |
| Lecturas simuladas | `ui/lecturas/LecturasViewModel.kt` | `simularRiego()` |
| Recordatorios (campana) | `domain/alertas/GeneradorAlertas.kt` | `generar()` |

### Formularios
| Te piden | Archivo | Función / parte |
|---|---|---|
| Que el formulario se limpie al guardar o cancelar | cada `*ViewModel.kt` | `limpiarFormulario()` |
| Que un formulario nuevo parta vacío | cada `*ViewModel.kt` | `abrirFormularioNuevo()` |
| Que al editar se carguen los datos | cada `*ViewModel.kt` | `editarSector()`, `editarCultivo()`, `editarTarea()` |
| Que si falla se conserven los datos | cada `*ViewModel.kt` | bloque `catch` de `guardar…()` |
| Que no se guarde dos veces | cada `*ViewModel.kt` | `formulario.guardando` al inicio de `guardar…()` |
| Que no se pierdan datos al girar | cada `*ViewModel.kt` + `*UiState.kt` | el ViewModel sobrevive a la rotación |
| El diálogo de borrar al girar | `ui/sectores/PantallaSectores.kt` | `rememberSaveable { idPorBorrar }` |

### Validaciones (`domain/validation/`)
| Formulario | Archivo |
|---|---|
| Login, registro, recuperación y perfil | `ValidadorAcceso.kt` |
| Sector | `ValidadorSectores.kt` |
| Cultivo | `ValidadorCultivos.kt` |
| Tarea y entrega (foto obligatoria) | `ValidadorTareas.kt` |
| Problema y seguimiento | `ValidadorProblemas.kt` |
| Reglas comunes (texto, correo, fecha, número) | `ValidacionesHuerto.kt` |

### Enum
| Enum | Archivo |
|---|---|
| `TipoCuenta` (ADMINISTRADOR, DOCENTE, ALUMNO, ENCARGADO) | `domain/model/Cuenta.kt` |
| `EstadoTarea` (PENDIENTE, PENDIENTE_DE_VALIDACION, VALIDADA, RECHAZADA), `TipoTarea` | `domain/model/Tarea.kt` |
| `EstadoSector` | `domain/model/Sector.kt` |
| `EstadoCultivo` | `domain/model/Cultivo.kt` |
| `EstadoProblema`, `TipoProblema` | `domain/model/Problema.kt` |
| Cómo Room guarda los enum | `data/local/ConvertidoresHuerto.kt` |

### Base de datos (Room)
| Te piden | Archivo | Función / parte |
|---|---|---|
| La base y su versión | `data/local/BaseDatosHuerto.kt` | `@Database` (versión 4) |
| Las migraciones | `data/local/BaseDatosHuerto.kt` | `MIGRACION_1_2`, `MIGRACION_2_3`, `MIGRACION_3_4` |
| Las consultas SQL | `data/local/HuertoDao.kt` | `@Query`, `@Insert`, `@Update`, `@Delete` |
| Las tablas | `domain/model/` | `@Entity` en Sector, Cultivo, Tarea, Problema, Usuario |

### Diseño, navegación y animaciones
| Te piden | Archivo | Función / parte |
|---|---|---|
| Colores | `ui/theme/Color.kt` | |
| Tema claro / oscuro | `ui/theme/Theme.kt` | `TemaHuerto()` |
| Tipografía | `ui/theme/Type.kt` | |
| Color de cada estado | `ui/components/TonosEstado.kt` | `tono()` |
| Navegación entre pantallas | `ui/navigation/RecorridoHuerto.kt` | `NavHost` |
| Nombres de las rutas | `ui/navigation/RutasHuerto.kt` | |
| Barra superior e inferior | `ui/navigation/BarrasHuerto.kt` | `BarraSuperiorHuerto()`, `BarraInferiorHuerto()` |
| Menú de bienvenida | `ui/inicio/PantallaInicio.kt` | |
| Animación de formularios | `ui/components/TarjetaFormulario.kt` | `AnimatedVisibility` |
| Animación de mensajes de error | `ui/components/MensajesHuerto.kt` | `ErrorHuerto()` |
| Animación de estado de tarea | `ui/components/EtiquetaEstado.kt` | `animateColorAsState`, `AnimatedContent` |
| Animación de lecturas | `ui/lecturas/TarjetaLectura.kt` | `animateFloatAsState` |
| Cambio entre pantallas | `ui/navigation/RecorridoHuerto.kt` | `fadeIn` / `fadeOut` |
| Dónde se crean los ViewModels | `ui/FabricaViewModels.kt` | |

## Pruebas

| Tipo | Carpeta | Cómo se ejecutan |
|---|---|---|
| Unitarias (JUnit) | `app/src/test/java/cl/duoc/fotomotion/` | clic derecho en la carpeta `test` → *Run Tests* |
| Cobertura (Kover) | — | `.\gradlew.bat :app:koverHtmlReport` y abrir `app/build/reports/kover/html/index.html` |
| Instrumentadas (emulador) | `app/src/androidTest/java/cl/duoc/fotomotion/` | con el emulador abierto: clic derecho → *Run Tests* |
| Microservicios | `backend/ms-huerto/src/test`, `backend/ms-usuarios/src/test` | en IntelliJ: clic derecho en `test` → *Run Tests* |

Cada ViewModel tiene su prueba en la misma ruta dentro de `test/`
(por ejemplo, `ui/tareas/TareasViewModelTest.kt`). La base falsa que usan las pruebas está en `prueba/HuertoDaoEnMemoria.kt`, y los servidores falsos en `prueba/HuertoApiEnMemoria.kt` y `prueba/UsuariosApiEnMemoria.kt`.
