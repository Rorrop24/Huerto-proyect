package cl.duoc.fotomotion.domain.error

// Errores propios de la app (jerarquía de excepciones):
// el ViewModel muestra el mensaje de cualquier ErrorHuerto sin saber cuál de ellos ocurrió.
sealed class ErrorHuerto(mensaje: String) : Exception(mensaje)

// El servidor no respondió: backend apagado, sin internet o dirección incorrecta.
class SinConexion : ErrorHuerto("Sin conexión con el servidor. Revisa que los microservicios estén encendidos.")

// El servidor respondió con un error de regla de negocio (por ejemplo 409 "El sector está fuera de uso.").
class RechazoServidor(val codigoHttp: Int, mensaje: String) : ErrorHuerto(mensaje)

// Mensaje para mostrar al usuario: el del error propio o uno general si fue otro problema.
fun Throwable.mensajePara(mensajeGeneral: String): String = (this as? ErrorHuerto)?.message ?: mensajeGeneral

// Mensaje cuando falla la actualización desde el servidor: los datos guardados en el teléfono se siguen viendo.
fun Throwable.mensajeAlSincronizar(): String =
    if (this is SinConexion) "Sin conexión: se muestran los datos guardados en el teléfono."
    else mensajePara("No se pudieron actualizar los datos del servidor.")
