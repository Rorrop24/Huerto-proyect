package cl.duoc.fotomotion.domain.model

// Clima actual obtenido de la API externa (Open-Meteo) para la ubicación del dispositivo.
data class Clima(
    val lugar: String,
    val temperatura: Double,
    val humedad: Int,
    val precipitacion: Double,
    val viento: Double,
    val codigoTiempo: Int,
    val hora: String
) {
    // Los códigos son los de la Organización Meteorológica Mundial (WMO) que usa Open-Meteo.
    val estaLloviendo: Boolean get() = precipitacion > 0.2 || codigoTiempo in 51..67 || codigoTiempo in 80..82 || codigoTiempo in 95..99

    val descripcion: String get() = when (codigoTiempo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Neblina"
        in 51..57 -> "Llovizna"
        in 61..67, in 80..82 -> "Lluvia"
        in 71..77, 85, 86 -> "Nieve"
        in 95..99 -> "Tormenta"
        else -> "Sin datos"
    }

    // Consejo para el huerto según el clima de ahora.
    val recomendacionRiego: String get() = when {
        estaLloviendo -> "Está lloviendo: hoy no hace falta regar."
        temperatura >= 28 -> "Hace calor: riega temprano o al atardecer."
        humedad < 40 -> "El aire está seco: revisa la humedad del suelo antes de regar."
        else -> "Clima templado: sigue la frecuencia de riego de cada cultivo."
    }
}
