package cl.duoc.fotomotion.ui.perfil

import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.prueba.Datos
import cl.duoc.fotomotion.prueba.HuertoDaoEnMemoria
import cl.duoc.fotomotion.prueba.ReglaCorrutinas
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PerfilViewModelTest {
    @get:Rule val reglaCorrutinas = ReglaCorrutinas()
    private val dao = HuertoDaoEnMemoria()
    private val viewModel = PerfilViewModel(Datos.repositorioCuentas(dao))
    private var cuentaRecibida: Cuenta? = null

    @Test
    fun cargaLosDatosYGuardaElPerfil() = runTest {
        viewModel.cargar(Datos.mateo)
        assertEquals("Estudiante Mateo Rojas", viewModel.uiState.value.textoNombre)
        assertEquals("mateo@huerto.cl", viewModel.uiState.value.textoCorreo)

        viewModel.escribirNombre("Mateo Rojas")
        viewModel.guardarPerfil(Datos.mateo) { cuenta -> cuentaRecibida = cuenta }
        assertEquals("Mateo Rojas", cuentaRecibida?.nombre)
        assertEquals("Perfil actualizado.", viewModel.uiState.value.aviso)
        assertFalse(viewModel.uiState.value.guardando)
    }

    @Test
    fun validaElPerfilYAvisaSiElCorreoYaExiste() = runTest {
        viewModel.cargar(Datos.mateo)
        viewModel.escribirNombre("Al")
        viewModel.escribirCorreo("correo-malo")
        viewModel.guardarPerfil(Datos.mateo) { cuenta -> cuentaRecibida = cuenta }
        assertEquals("Usa entre 3 y 50 caracteres.", viewModel.uiState.value.errorNombre)
        assertEquals("Escribe un correo válido, por ejemplo nombre@huerto.cl.", viewModel.uiState.value.errorCorreo)

        viewModel.escribirNombre("Mateo")
        viewModel.escribirCorreo("sofia@huerto.cl")
        viewModel.guardarPerfil(Datos.mateo) { cuenta -> cuentaRecibida = cuenta }
        assertEquals("Ese correo ya tiene una cuenta.", viewModel.uiState.value.aviso)
        // Si falla, lo escrito se conserva.
        assertEquals("sofia@huerto.cl", viewModel.uiState.value.textoCorreo)
        assertNull(cuentaRecibida)
    }

    @Test
    fun cambiaLaContrasenaYVaciaLosCampos() = runTest {
        viewModel.cambiarContrasena(Datos.mateo)
        assertEquals("Escribe tu contraseña actual.", viewModel.uiState.value.errorActual)
        assertEquals("Escribe una contraseña.", viewModel.uiState.value.errorNueva)
        assertEquals("Repite la contraseña.", viewModel.uiState.value.errorConfirmacion)

        viewModel.escribirActual("Mateo2026")
        viewModel.escribirNueva("Mateo2026")
        viewModel.escribirConfirmacion("Mateo2026")
        viewModel.cambiarContrasena(Datos.mateo)
        assertEquals("La contraseña nueva debe ser distinta a la actual.", viewModel.uiState.value.errorNueva)

        viewModel.escribirActual("Incorrecta1")
        viewModel.escribirNueva("Nueva2026")
        viewModel.escribirConfirmacion("Nueva2026")
        viewModel.cambiarContrasena(Datos.mateo)
        assertEquals("La contraseña actual no es correcta.", viewModel.uiState.value.aviso)

        viewModel.escribirActual("Mateo2026")
        viewModel.cambiarContrasena(Datos.mateo)
        assertEquals("Contraseña cambiada.", viewModel.uiState.value.aviso)
        assertEquals("", viewModel.uiState.value.textoActual)
        assertEquals("", viewModel.uiState.value.textoNueva)
    }

    @Test
    fun noGuardaDosVecesYNoMuestraErrorSiSeCancela() = runTest {
        viewModel.cargar(Datos.mateo)
        dao.pausa = CompletableDeferred()
        viewModel.guardarPerfil(Datos.mateo) { cuenta -> cuentaRecibida = cuenta }
        assertTrue(viewModel.uiState.value.guardando)
        viewModel.guardarPerfil(Datos.mateo) { }
        viewModel.cambiarContrasena(Datos.mateo)
        dao.pausa?.complete(Unit)
        assertNotNull(cuentaRecibida)

        dao.cancelar = true
        viewModel.escribirNombre("Mateo R.")
        viewModel.guardarPerfil(Datos.mateo) { }
        assertEquals("", viewModel.uiState.value.aviso)
        assertFalse(viewModel.uiState.value.guardando)
    }
}
