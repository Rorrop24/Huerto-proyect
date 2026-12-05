package cl.duoc.fotomotion.ui.lecturas

import org.junit.Assert.assertNull
import org.junit.Rule
import cl.duoc.fotomotion.prueba.ReglaCorrutinas
import kotlinx.coroutines.CompletableDeferred
import cl.duoc.fotomotion.data.remote.dto.ClimaDto
import cl.duoc.fotomotion.data.repository.RepositorioClima
import cl.duoc.fotomotion.prueba.ClimaApiFalsa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LecturasViewModelTest {
    @Test
    fun simularRiegoAlternaLaHumedadDelInvernadero() {
        val viewModel = LecturasViewModel(RepositorioClima(ClimaApiFalsa()))
        assertTrue(viewModel.uiState.value.lecturas.first().humedadBaja)

        viewModel.simularRiego()
        assertEquals(60, viewModel.uiState.value.lecturas.first().humedadSuelo)
        assertFalse(viewModel.uiState.value.lecturas.first().humedadBaja)

        viewModel.simularRiego()
        assertEquals(22, viewModel.uiState.value.lecturas.first().humedadSuelo)
        assertEquals(2, viewModel.uiState.value.cantidadSimulaciones)
        // El patio no cambia.
        assertEquals(65, viewModel.uiState.value.lecturas[1].humedadSuelo)
    }

    @get:Rule val reglaCorrutinas = ReglaCorrutinas()
    private val api = ClimaApiFalsa()
    private val conClima = LecturasViewModel(RepositorioClima(api))

    @Test
    fun cargaElClimaDeLaUbicacion() {
        conClima.cargarClima(-33.4, -70.6, "Patio del colegio")
        val clima = conClima.uiState.value.clima
        assertEquals("Patio del colegio", clima?.lugar)
        assertEquals(24.5, clima?.temperatura ?: 0.0, 0.01)
        assertEquals("Parcialmente nublado", clima?.descripcion)
        assertEquals(-33.4, api.ultimaLatitud, 0.001)
        assertFalse(conClima.uiState.value.cargandoClima)
    }

    @Test
    fun avisaSiNoHayConexionOSiLaApiNoEnviaDatos() {
        api.sinConexion = true
        conClima.cargarClima(-33.4, -70.6, "Patio")
        assertEquals("Sin conexión con el servidor. Revisa que los microservicios estén encendidos.", conClima.uiState.value.avisoClima)
        api.sinConexion = false
        api.respuesta = ClimaDto()
        conClima.cargarClima(-33.4, -70.6, "Patio")
        assertEquals("La API de clima no envió datos.", conClima.uiState.value.avisoClima)
        assertNull(conClima.uiState.value.clima)
    }

    @Test
    fun noConsultaDosVecesALaVez() {
        api.pausa = CompletableDeferred()
        conClima.cargarClima(-33.4, -70.6, "Primero")
        assertTrue(conClima.uiState.value.cargandoClima)
        conClima.cargarClima(10.0, 10.0, "Segundo")
        api.pausa?.complete(Unit)
        assertEquals("Primero", conClima.uiState.value.clima?.lugar)
    }
}
