package cl.duoc.fotomotion.data.remote

import cl.duoc.fotomotion.data.remote.dto.ClimaDto
import retrofit2.http.GET
import retrofit2.http.Query

// API externa pública: Open-Meteo (https://open-meteo.com). Entrega el clima actual de una coordenada.
interface ClimaApi {
    @GET("forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") datos: String = "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m,weather_code",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaDto
}
