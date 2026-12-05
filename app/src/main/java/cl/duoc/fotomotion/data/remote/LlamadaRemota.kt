package cl.duoc.fotomotion.data.remote

import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.error.SinConexion
import java.io.IOException
import retrofit2.HttpException

// Ejecuta una llamada al servidor y traduce los errores de red a los errores propios de la app:
// - sin respuesta (backend apagado, sin internet)  -> SinConexion
// - respuesta con error (400, 404, 409...)        -> RechazoServidor con el mensaje que mandó el backend
suspend fun <T> llamarServidor(llamada: suspend () -> T): T {
    try {
        return llamada()
    } catch (error: HttpException) {
        val cuerpo = try { error.response()?.errorBody()?.string() } catch (_: IOException) { null }
        throw RechazoServidor(error.code(), leerMensaje(cuerpo) ?: "El servidor rechazó la operación (${error.code()}).")
    } catch (_: IOException) {
        throw SinConexion()
    }
}

// Los microservicios responden los errores como {"status":409,"mensaje":"..."}: se rescata el mensaje.
fun leerMensaje(cuerpo: String?): String? =
    cuerpo?.let { texto -> Regex("\"mensaje\"\\s*:\\s*\"([^\"]*)\"").find(texto)?.groupValues?.get(1) }
