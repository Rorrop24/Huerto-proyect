package cl.duoc.fotomotion.prueba

import cl.duoc.fotomotion.data.remote.ClimaApi
import cl.duoc.fotomotion.data.remote.dto.ClimaActualDto
import cl.duoc.fotomotion.data.remote.dto.ClimaDto
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred

// API de clima falsa: responde lo que la prueba le indique, sin internet.
class ClimaApiFalsa(var respuesta: ClimaDto = ClimaDto(ClimaActualDto("2026-11-11T10:00", 24.5, 55, 0.0, 12.0, 1))) : ClimaApi {
    var sinConexion = false
    var ultimaLatitud = 0.0
    var pausa: CompletableDeferred<Unit>? = null

    override suspend fun climaActual(latitud: Double, longitud: Double, datos: String, zonaHoraria: String): ClimaDto {
        pausa?.await()
        if (sinConexion) throw IOException("Sin red")
        ultimaLatitud = latitud
        return respuesta
    }
}
