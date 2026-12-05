package cl.duoc.fotomotion.prueba

import cl.duoc.fotomotion.data.remote.UsuariosApi
import cl.duoc.fotomotion.data.remote.dto.*
import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.model.CuentasDemo
import cl.duoc.fotomotion.domain.model.TipoCuenta
import cl.duoc.fotomotion.domain.model.Usuario
import java.io.IOException

// Microservicio de usuarios falso para las pruebas: aplica las mismas reglas que backend/ms-usuarios.
// Parte con las 6 cuentas de demostración. Como es un servidor de prueba guarda la contraseña sin cifrar.
class UsuariosApiEnMemoria(private val dao: HuertoDaoEnMemoria) : UsuariosApi {
    data class CuentaServidor(val id: Long, val nombre: String, val correo: String, val rol: String, val contrasena: String)

    val cuentas = CuentasDemo.lista.map { demo ->
        CuentaServidor(demo.id.toLong(), demo.nombre, demo.correo, demo.rol.name, demo.contrasena)
    }.toMutableList()
    var codigoRecuperacion: String? = null
    // Si se asigna, el servidor responde este error en la próxima llamada (por ejemplo un 500).
    var rechazoForzado: RechazoServidor? = null
    private var siguienteId = 7L

    private suspend fun responder() {
        dao.simularBase()
        if (dao.sinConexion) throw IOException("Sin red")
        rechazoForzado?.let { rechazo -> throw rechazo }
    }

    private fun CuentaServidor.comoDto() = UsuarioDto(id, Usuario.codigoParaId(id.toInt()), nombre, correo, rol)
    private fun buscar(id: Long) = cuentas.find { cuenta -> cuenta.id == id } ?: throw RechazoServidor(404, "Usuario no encontrado.")
    private fun porCorreo(correo: String) = cuentas.find { cuenta -> cuenta.correo == correo }
    private fun reemplazar(cuenta: CuentaServidor): UsuarioDto {
        cuentas.replaceAll { actual -> if (actual.id == cuenta.id) cuenta else actual }
        return cuenta.comoDto()
    }

    override suspend fun listarUsuarios(): List<UsuarioDto> { responder(); return cuentas.map { it.comoDto() } }

    override suspend fun ingresar(datos: LoginDto): UsuarioDto {
        responder()
        val cuenta = porCorreo(datos.correo)
        if (cuenta == null || cuenta.contrasena != datos.contrasena) throw RechazoServidor(401, "Correo o contraseña incorrectos.")
        return cuenta.comoDto()
    }

    override suspend fun registrar(datos: RegistroDto): UsuarioDto {
        responder()
        if (porCorreo(datos.correo) != null) throw RechazoServidor(409, "Ese correo ya tiene una cuenta.")
        val nueva = CuentaServidor(siguienteId++, datos.nombre, datos.correo, TipoCuenta.ALUMNO.name, datos.contrasena)
        cuentas.add(nueva)
        return nueva.comoDto()
    }

    override suspend fun actualizarPerfil(id: Long, datos: PerfilDto): UsuarioDto {
        responder()
        val cuenta = buscar(id)
        if (datos.correo != cuenta.correo && porCorreo(datos.correo) != null) throw RechazoServidor(409, "Ese correo ya tiene una cuenta.")
        return reemplazar(cuenta.copy(nombre = datos.nombre, correo = datos.correo))
    }

    override suspend fun cambiarContrasena(id: Long, datos: CambioContrasenaDto): UsuarioDto {
        responder()
        val cuenta = buscar(id)
        if (cuenta.contrasena != datos.actual) throw RechazoServidor(400, "La contraseña actual no es correcta.")
        return reemplazar(cuenta.copy(contrasena = datos.nueva))
    }

    override suspend fun solicitarRecuperacion(datos: RecuperacionDto): RecuperacionRespuestaDto {
        responder()
        porCorreo(datos.correo) ?: throw RechazoServidor(404, "No hay una cuenta con ese correo.")
        codigoRecuperacion = "123456"
        return RecuperacionRespuestaDto("Te enviamos un código de 6 dígitos.", "123456")
    }

    override suspend fun restablecerContrasena(datos: RestablecerDto): UsuarioDto {
        responder()
        val cuenta = porCorreo(datos.correo) ?: throw RechazoServidor(404, "No hay una cuenta con ese correo.")
        if (datos.codigo != codigoRecuperacion) throw RechazoServidor(400, "El código no es válido o ya venció.")
        codigoRecuperacion = null
        return reemplazar(cuenta.copy(contrasena = datos.contrasena))
    }

    override suspend fun cambiarRol(id: Long, datos: CambioRolDto): UsuarioDto {
        responder()
        return reemplazar(buscar(id).copy(rol = datos.rol))
    }

    override suspend fun eliminarUsuario(id: Long) {
        responder()
        cuentas.remove(buscar(id))
    }
}
