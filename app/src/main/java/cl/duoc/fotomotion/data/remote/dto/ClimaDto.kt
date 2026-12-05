package cl.duoc.fotomotion.data.remote.dto

import com.google.gson.annotations.SerializedName

// Respuesta de la API externa Open-Meteo (solo los datos que usa la app).
// @SerializedName traduce los nombres del JSON ("temperature_2m") a nombres en español.
data class ClimaDto(@SerializedName("current") val actual: ClimaActualDto? = null)

data class ClimaActualDto(
    @SerializedName("time") val hora: String? = null,
    @SerializedName("temperature_2m") val temperatura: Double? = null,
    @SerializedName("relative_humidity_2m") val humedad: Int? = null,
    @SerializedName("precipitation") val precipitacion: Double? = null,
    @SerializedName("wind_speed_10m") val viento: Double? = null,
    @SerializedName("weather_code") val codigoTiempo: Int? = null
)
