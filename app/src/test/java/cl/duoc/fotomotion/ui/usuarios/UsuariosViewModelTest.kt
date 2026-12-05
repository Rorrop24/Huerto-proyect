package cl.duoc.fotomotion.ui.usuarios

import cl.duoc.fotomotion.domain.model.TipoCuenta
import cl.duoc.fotomotion.prueba.Datos
import cl.duoc.fotomotion.prueba.HuertoDaoEnMemoria
import cl.duoc.fotomotion.prueba.ReglaCorrutinas
import cl.duoc.fotomotion.prueba.UsuariosApiEnMemoria
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class UsuariosViewModelTest {
    @get:Rule val reglaCorrutinas = ReglaCorrutinas()
    private val dao = HuertoDaoEnMemoria()
    private val servidor = UsuariosApiEnMemoria(dao)
    private val viewModel = UsuariosViewModel(Datos.repositorioCuentas(dao, servidor))

    private fun cuenta(correo: String) = viewModel.uiState.value.usuarios.single { usuario -> usuario.correo == correo }

    @Test
    fun muestraTodasLasCuentasDelServidor() = runTest {
        viewModel.actualizar()
        assertEquals(6, viewModel.uiState.value.usuarios.size)
        assertEquals(TipoCuenta.ADMINISTRADOR, cuenta("admin@huerto.cl").tipo)
    }

    @Test
    fun elAdministradorCambiaRolesYEliminaCuentas() = runTest {
        viewModel.actualizar()
        viewModel.cambiarRol(Datos.administradora, cuenta("diego@huerto.cl"), TipoCuenta.ENCARGADO)
        assertEquals("Rol de Estudiante Diego Pérez cambiado a Encargado de mantenimiento.", viewModel.uiState.value.aviso)
        assertEquals(TipoCuenta.ENCARGADO, cuenta("diego@huerto.cl").tipo)

        viewModel.eliminarUsuario(Datos.administradora, cuenta("diego@huerto.cl"))
        assertEquals("Cuenta de Estudiante Diego Pérez eliminada.", viewModel.uiState.value.aviso)
        assertEquals(5, viewModel.uiState.value.usuarios.size)
    }

    @Test
    fun elAdministradorNoSeCambiaNiSeEliminaASiMismo() = runTest {
        viewModel.actualizar()
        viewModel.cambiarRol(Datos.administradora, cuenta("admin@huerto.cl"), TipoCuenta.DOCENTE)
        assertEquals("No puedes cambiar tu propio rol.", viewModel.uiState.value.aviso)
        viewModel.eliminarUsuario(Datos.administradora, cuenta("admin@huerto.cl"))
        assertEquals("No puedes eliminar tu propia cuenta.", viewModel.uiState.value.aviso)
        assertEquals(TipoCuenta.ADMINISTRADOR, cuenta("admin@huerto.cl").tipo)
    }

    @Test
    fun soloElAdministradorPuedeGestionarYNoHaceNadaSiElRolEsElMismo() = runTest {
        viewModel.actualizar()
        viewModel.cambiarRol(Datos.docente, cuenta("mateo@huerto.cl"), TipoCuenta.DOCENTE)
        viewModel.eliminarUsuario(Datos.docente, cuenta("mateo@huerto.cl"))
        viewModel.cambiarRol(Datos.administradora, cuenta("mateo@huerto.cl"), TipoCuenta.ALUMNO)
        assertEquals("", viewModel.uiState.value.aviso)
        assertEquals(TipoCuenta.ALUMNO, cuenta("mateo@huerto.cl").tipo)
    }

    @Test
    fun avisaSinConexionYErroresDelServidor() = runTest {
        dao.sinConexion = true
        viewModel.actualizar()
        assertEquals("Sin conexión: se muestran los datos guardados en el teléfono.", viewModel.uiState.value.aviso)
        dao.sinConexion = false
        viewModel.actualizar()
        servidor.cuentas.removeAll { usuario -> usuario.correo == "sofia@huerto.cl" }
        viewModel.eliminarUsuario(Datos.administradora, cuenta("sofia@huerto.cl"))
        assertEquals("Usuario no encontrado.", viewModel.uiState.value.aviso)
    }

    @Test
    fun noRepiteOperacionesMientrasGuardaYNoAvisaSiSeCancela() = runTest {
        viewModel.actualizar()
        dao.pausa = CompletableDeferred()
        viewModel.cambiarRol(Datos.administradora, cuenta("mateo@huerto.cl"), TipoCuenta.DOCENTE)
        assertTrue(viewModel.uiState.value.guardando)
        viewModel.eliminarUsuario(Datos.administradora, cuenta("sofia@huerto.cl"))
        dao.pausa?.complete(Unit)
        assertEquals(6, viewModel.uiState.value.usuarios.size)

        // Si la operación se cancela, no queda la barra de carga ni un error.
        dao.cancelar = true
        viewModel.actualizar()
        viewModel.eliminarUsuario(Datos.administradora, cuenta("sofia@huerto.cl"))
        assertFalse(viewModel.uiState.value.guardando)
    }
}
