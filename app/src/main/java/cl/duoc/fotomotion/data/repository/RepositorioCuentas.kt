package cl.duoc.fotomotion.data.repository

import cl.duoc.fotomotion.data.local.HuertoDao
import cl.duoc.fotomotion.data.remote.UsuariosApi
import cl.duoc.fotomotion.data.remote.aCuenta
import cl.duoc.fotomotion.data.remote.dto.*
import cl.duoc.fotomotion.data.remote.llamarServidor
import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.error.SinConexion
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.domain.model.TipoCuenta
import cl.duoc.fotomotion.domain.model.Usuario
import cl.duoc.fotomotion.domain.seguridad.CifradorContrasenas
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Respuesta del paso 1 de "Olvidé mi contraseña".
data class SolicitudRecuperacion(val mensaje: String, val codigoDemo: String)

// Cuentas de usuario: login, registro, perfil, recuperación de contraseña y administración de usuarios.
//
// Externo: el microservicio ms-usuarios es el dueño de las cuentas.
// Local: Room guarda una copia de cada cuenta (con el hash de su contraseña, nunca el texto) para poder
// iniciar sesión sin conexión y para listar estudiantes al asignar tareas.
// El despachador del cifrado se puede cambiar en las pruebas para que todo ocurra de inmediato.
class RepositorioCuentas(
    private val dao: HuertoDao,
    private val api: UsuariosApi,
    private val despachadorCifrado: CoroutineDispatcher = Dispatchers.Default
) {
    // Estudiantes a los que el docente puede asignar tareas.
    fun leerEstudiantes() = dao.observarUsuariosPorRol(TipoCuenta.ALUMNO)
        .map { usuarios -> usuarios.map(Usuario::aCuenta) }

    // Todas las cuentas (pantalla de administración).
    fun leerUsuarios() = dao.observarUsuarios().map { usuarios -> usuarios.map(Usuario::aCuenta) }

    // Ingresa con el microservicio. Si no hay conexión, revisa la copia local.
    // Devuelve null si el correo o la contraseña no son correctos.
    suspend fun ingresar(correo: String, contrasena: String): Cuenta? {
        val correoNormalizado = correo.trim().lowercase()
        return try {
            val cuenta = llamarServidor { api.ingresar(LoginDto(correoNormalizado, contrasena)) }.aCuenta()
            guardarCopiaLocal(cuenta, contrasena)
            cuenta
        } catch (rechazo: RechazoServidor) {
            if (rechazo.codigoHttp == 401) null else throw rechazo
        } catch (_: SinConexion) {
            ingresarSinConexion(correoNormalizado, contrasena)
        }
    }

    private suspend fun ingresarSinConexion(correo: String, contrasena: String): Cuenta? {
        val usuario = dao.buscarUsuarioPorCorreo(correo) ?: throw SinConexion()
        if (usuario.hashContrasena.isBlank()) throw SinConexion()
        val coincide = withContext(despachadorCifrado) {
            CifradorContrasenas.verificar(contrasena, usuario.hashContrasena, usuario.sal)
        }
        return if (coincide) usuario.aCuenta() else null
    }

    // Las cuentas nuevas siempre son de estudiante. Devuelve null si el correo ya está registrado.
    suspend fun registrarEstudiante(nombre: String, correo: String, contrasena: String): Cuenta? {
        val datos = RegistroDto(nombre.trim(), correo.trim().lowercase(), contrasena)
        return try {
            val cuenta = llamarServidor { api.registrar(datos) }.aCuenta()
            guardarCopiaLocal(cuenta, contrasena)
            cuenta
        } catch (rechazo: RechazoServidor) {
            if (rechazo.codigoHttp == 409) null else throw rechazo
        }
    }

    // Trae las cuentas del servidor a la copia local (sin perder los hashes ya guardados).
    suspend fun sincronizarUsuarios() {
        val cuentas = llamarServidor { api.listarUsuarios() }.map { dto -> dto.aCuenta() }
        cuentas.forEach { cuenta ->
            val local = dao.buscarUsuarioPorId(cuenta.id)
            dao.agregarUsuario(Usuario(cuenta.id, cuenta.nombre, cuenta.correo, cuenta.tipo,
                local?.hashContrasena.orEmpty(), local?.sal.orEmpty()))
        }
        dao.borrarUsuariosExcepto(cuentas.map { cuenta -> cuenta.id })
    }

    // Modificación del perfil: devuelve la cuenta con los datos nuevos.
    suspend fun actualizarPerfil(cuenta: Cuenta, nombre: String, correo: String): Cuenta {
        val actualizada = llamarServidor { api.actualizarPerfil(cuenta.id.toLong(), PerfilDto(nombre.trim(), correo.trim().lowercase())) }.aCuenta()
        val local = dao.buscarUsuarioPorId(cuenta.id)
        dao.agregarUsuario(Usuario(actualizada.id, actualizada.nombre, actualizada.correo, actualizada.tipo,
            local?.hashContrasena.orEmpty(), local?.sal.orEmpty()))
        return actualizada
    }

    suspend fun cambiarContrasena(cuenta: Cuenta, actual: String, nueva: String) {
        llamarServidor { api.cambiarContrasena(cuenta.id.toLong(), CambioContrasenaDto(actual, nueva)) }
        guardarCopiaLocal(cuenta, nueva)
    }

    // Paso 1 de "Olvidé mi contraseña": el servidor genera un código de 6 dígitos.
    suspend fun solicitarRecuperacion(correo: String): SolicitudRecuperacion {
        val respuesta = llamarServidor { api.solicitarRecuperacion(RecuperacionDto(correo.trim().lowercase())) }
        return SolicitudRecuperacion(respuesta.mensaje.orEmpty(), respuesta.codigoDemo.orEmpty())
    }

    // Paso 2: con el código se define una contraseña nueva.
    suspend fun restablecerContrasena(correo: String, codigo: String, nueva: String): Cuenta {
        val cuenta = llamarServidor { api.restablecerContrasena(RestablecerDto(correo.trim().lowercase(), codigo.trim(), nueva)) }.aCuenta()
        guardarCopiaLocal(cuenta, nueva)
        return cuenta
    }

    // ---------- Administración (solo administrador) ----------
    suspend fun cambiarRol(cuenta: Cuenta, rolNuevo: TipoCuenta) {
        val actualizada = llamarServidor { api.cambiarRol(cuenta.id.toLong(), CambioRolDto(rolNuevo.name)) }.aCuenta()
        val local = dao.buscarUsuarioPorId(cuenta.id)
        dao.agregarUsuario(Usuario(actualizada.id, actualizada.nombre, actualizada.correo, actualizada.tipo,
            local?.hashContrasena.orEmpty(), local?.sal.orEmpty()))
    }

    suspend fun eliminarUsuario(cuenta: Cuenta) {
        llamarServidor { api.eliminarUsuario(cuenta.id.toLong()) }
        dao.eliminarUsuario(cuenta.id)
    }

    // Guarda la cuenta en Room con el hash de la contraseña (nunca el texto) para entrar sin conexión.
    private suspend fun guardarCopiaLocal(cuenta: Cuenta, contrasena: String) {
        val cifrada = withContext(despachadorCifrado) { CifradorContrasenas.cifrar(contrasena) }
        dao.agregarUsuario(Usuario(cuenta.id, cuenta.nombre, cuenta.correo, cuenta.tipo, cifrada.hash, cifrada.sal))
    }
}
