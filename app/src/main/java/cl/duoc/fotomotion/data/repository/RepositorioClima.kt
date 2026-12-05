package cl.duoc.fotomotion.data.repository

import cl.duoc.fotomotion.data.remote.ClimaApi
import cl.duoc.fotomotion.data.remote.aModelo
import cl.duoc.fotomotion.data.remote.llamarServidor
import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.model.Clima

// API externa de clima (Open-Meteo). No se guarda en Room ni pasa por los microservicios propios:
// se consulta cada vez que se abre la pantalla de clima.
class RepositorioClima(private val api: ClimaApi) {
    suspend fun climaActual(latitud: Double, longitud: Double, lugar: String): Clima =
        llamarServidor { api.climaActual(latitud, longitud) }.aModelo(lugar)
            ?: throw RechazoServidor(200, "La API de clima no envió datos.")
}
