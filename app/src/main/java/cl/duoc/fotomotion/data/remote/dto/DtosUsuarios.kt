package cl.duoc.fotomotion.data.remote.dto

// DTO del microservicio de usuarios. La contraseña solo viaja al ingresar, registrarse o cambiarla;
// el servidor nunca la devuelve.

data class UsuarioDto(
    val id: Long? = null,
    val codigo: String? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val rol: String? = null
)

data class LoginDto(val correo: String, val contrasena: String)
data class RegistroDto(val nombre: String, val correo: String, val contrasena: String)
data class PerfilDto(val nombre: String, val correo: String)
data class CambioContrasenaDto(val actual: String, val nueva: String)
data class RecuperacionDto(val correo: String)
data class RestablecerDto(val correo: String, val codigo: String, val contrasena: String)
data class CambioRolDto(val rol: String)

// Respuesta del paso 1 de la recuperación. "codigoDemo" existe porque el proyecto no envía correos reales.
data class RecuperacionRespuestaDto(val mensaje: String? = null, val codigoDemo: String? = null)
