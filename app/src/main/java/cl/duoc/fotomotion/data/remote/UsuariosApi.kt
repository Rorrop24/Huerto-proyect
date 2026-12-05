package cl.duoc.fotomotion.data.remote

import cl.duoc.fotomotion.data.remote.dto.*
import retrofit2.http.*

// Endpoints del microservicio de usuarios (backend/ms-usuarios).
interface UsuariosApi {
    @GET("usuarios") suspend fun listarUsuarios(): List<UsuarioDto>
    @POST("usuarios/login") suspend fun ingresar(@Body datos: LoginDto): UsuarioDto
    @POST("usuarios/registro") suspend fun registrar(@Body datos: RegistroDto): UsuarioDto
    @PUT("usuarios/{id}/perfil") suspend fun actualizarPerfil(@Path("id") id: Long, @Body datos: PerfilDto): UsuarioDto
    @PUT("usuarios/{id}/contrasena") suspend fun cambiarContrasena(@Path("id") id: Long, @Body datos: CambioContrasenaDto): UsuarioDto
    @POST("usuarios/recuperacion") suspend fun solicitarRecuperacion(@Body datos: RecuperacionDto): RecuperacionRespuestaDto
    @POST("usuarios/recuperacion/confirmar") suspend fun restablecerContrasena(@Body datos: RestablecerDto): UsuarioDto
    @PUT("usuarios/{id}/rol") suspend fun cambiarRol(@Path("id") id: Long, @Body datos: CambioRolDto): UsuarioDto
    @DELETE("usuarios/{id}") suspend fun eliminarUsuario(@Path("id") id: Long)
}
