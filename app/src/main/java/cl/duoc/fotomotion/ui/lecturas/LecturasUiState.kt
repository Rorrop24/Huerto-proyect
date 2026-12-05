package cl.duoc.fotomotion.ui.lecturas

import cl.duoc.fotomotion.domain.model.Clima
import cl.duoc.fotomotion.domain.model.LecturaSensor

data class LecturasUiState(
    val lecturas: List<LecturaSensor> = emptyList(),
    val cantidadSimulaciones: Int = 0,
    // Clima real de la API externa (Open-Meteo) según la ubicación GPS.
    val clima: Clima? = null,
    val cargandoClima: Boolean = false,
    val avisoClima: String = ""
)
