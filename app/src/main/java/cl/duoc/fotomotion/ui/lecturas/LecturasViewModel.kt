package cl.duoc.fotomotion.ui.lecturas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.fotomotion.data.repository.RepositorioClima
import cl.duoc.fotomotion.domain.error.mensajePara
import cl.duoc.fotomotion.domain.model.LecturaSensor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Clima real (API externa Open-Meteo, según la ubicación GPS) y lecturas de ejemplo (no hay sensores físicos).
class LecturasViewModel(private val repositorioClima: RepositorioClima) : ViewModel() {
    private val _uiState = MutableStateFlow(LecturasUiState(lecturas = listOf(
        LecturaSensor("Invernadero de ejemplo", humedadSuelo = 22, temperatura = 25, humedadAmbiente = 70),
        LecturaSensor("Patio de ejemplo", humedadSuelo = 65, temperatura = 22, humedadAmbiente = 55)
    )))
    val uiState: StateFlow<LecturasUiState> = _uiState.asStateFlow()

    // Alterna la humedad del invernadero entre seca (22 %) y regada (60 %).
    fun simularRiego() {
        val actual = _uiState.value
        val primeraLectura = actual.lecturas.first()
        val regada = primeraLectura.copy(humedadSuelo = if (primeraLectura.humedadBaja) 60 else 22)
        _uiState.value = actual.copy(lecturas = listOf(regada) + actual.lecturas.drop(1),
            cantidadSimulaciones = actual.cantidadSimulaciones + 1)
    }

    // Consulta el clima de la ubicación recibida. Si no hay permiso de ubicación, la pantalla manda la del colegio.
    fun cargarClima(latitud: Double, longitud: Double, lugar: String) {
        if (_uiState.value.cargandoClima) return
        _uiState.value = _uiState.value.copy(cargandoClima = true, avisoClima = "")
        viewModelScope.launch {
            try {
                val clima = repositorioClima.climaActual(latitud, longitud, lugar)
                _uiState.value = _uiState.value.copy(clima = clima)
            } catch (problema: Exception) {
                if (problema is CancellationException) throw problema
                _uiState.value = _uiState.value.copy(avisoClima = problema.mensajePara("No se pudo obtener el clima."))
            } finally { _uiState.value = _uiState.value.copy(cargandoClima = false) }
        }
    }
}
