package cl.duoc.fotomotion.ui.acceso

import cl.duoc.fotomotion.domain.model.Cuenta
import kotlinx.coroutines.CompletableDeferred
import cl.duoc.fotomotion.domain.model.TipoCuenta
import cl.duoc.fotomotion.prueba.HuertoDaoEnMemoria
import cl.duoc.fotomotion.prueba.Datos
import cl.duoc.fotomotion.prueba.ReglaCorrutinas
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AccesoViewModelTest {
    @get:Rule val reglaCorrutinas = ReglaCorrutinas()
    private val dao = HuertoDaoEnMemoria().apply { agregarCuentasDemo() }
    private val viewModel = AccesoViewModel(Datos.repositorioCuentas(dao))

    @Test
    fun ingresaConLaCuentaDelDocente() = runTest {
        viewModel.escribirCorreo("docente@huerto.cl")
        viewModel.escribirContrasena("Docente2026")
        viewModel.ingresar()
        val cuenta = viewModel.uiState.value.cuentaActiva
        assertEquals(TipoCuenta.DOCENTE, cuenta?.tipo)
        assertEquals("USR-001", cuenta?.codigo)
        // La contraseña no queda guardada en el estado después de entrar.
        assertEquals("", viewModel.uiState.value.textoContrasena)
    }

    @Test
    fun conContrasenaIncorrectaNoEntraYBorraLaContrasena() = runTest {
        viewModel.escribirCorreo("mateo@huerto.cl")
        viewModel.escribirContrasena("Incorrecta1")
        viewModel.ingresar()
        val estado = viewModel.uiState.value
        assertNull(estado.cuentaActiva)
        assertEquals("Correo o contraseña incorrectos.", estado.aviso)
        assertEquals("mateo@huerto.cl", estado.textoCorreo)
        assertEquals("", estado.textoContrasena)
    }

    @Test
    fun validaElFormularioAntesDeConsultar() = runTest {
        viewModel.ingresar()
        assertEquals("Escribe tu correo.", viewModel.uiState.value.errorCorreo)
        assertEquals("Escribe tu contraseña.", viewModel.uiState.value.errorContrasena)
    }

    @Test
    fun registraUnEstudianteNuevoYNoDuplicaCorreos() = runTest {
        viewModel.cambiarModo(ModoAcceso.REGISTRARSE)
        viewModel.escribirNombre("Ana Pérez")
        viewModel.escribirCorreo("ana@huerto.cl")
        viewModel.escribirContrasena("Huerto123")
        viewModel.escribirConfirmacion("Huerto123")
        viewModel.registrarse()
        assertEquals(TipoCuenta.ALUMNO, viewModel.uiState.value.cuentaActiva?.tipo)

        viewModel.salirDeCuenta()
        viewModel.cambiarModo(ModoAcceso.REGISTRARSE)
        viewModel.escribirNombre("Otra Ana")
        viewModel.escribirCorreo("ana@huerto.cl")
        viewModel.escribirContrasena("Huerto456")
        viewModel.escribirConfirmacion("Huerto456")
        viewModel.registrarse()
        assertEquals("Ese correo ya está registrado.", viewModel.uiState.value.errorCorreo)
        assertNull(viewModel.uiState.value.cuentaActiva)
    }

    @Test
    fun elRegistroValidaLaConfirmacion() = runTest {
        viewModel.cambiarModo(ModoAcceso.REGISTRARSE)
        viewModel.escribirNombre("Ana")
        viewModel.escribirCorreo("ana@huerto.cl")
        viewModel.escribirContrasena("Huerto123")
        viewModel.escribirConfirmacion("Huerto999")
        viewModel.registrarse()
        assertEquals("Las contraseñas no coinciden.", viewModel.uiState.value.errorConfirmacion)
    }

    @Test
    fun unaCuentaDeEstudianteIngresaYSale() = runTest {
        viewModel.escribirCorreo("sofia@huerto.cl")
        viewModel.escribirContrasena("Sofia2026")
        assertEquals("sofia@huerto.cl", viewModel.uiState.value.textoCorreo)
        viewModel.ingresar()
        assertEquals("Estudiante Sofía Muñoz", viewModel.uiState.value.cuentaActiva?.nombre)
        viewModel.salirDeCuenta()
        assertNull(viewModel.uiState.value.cuentaActiva)
    }

    @Test
    fun siLaBaseFallaSeAvisa() = runTest {
        dao.fallar = true
        viewModel.escribirCorreo("docente@huerto.cl")
        viewModel.escribirContrasena("Docente2026")
        viewModel.ingresar()
        assertEquals("No se pudo iniciar sesión. Intenta nuevamente.", viewModel.uiState.value.aviso)

        viewModel.cambiarModo(ModoAcceso.REGISTRARSE)
        viewModel.escribirNombre("Ana Pérez")
        viewModel.escribirCorreo("ana@huerto.cl")
        viewModel.escribirContrasena("Huerto123")
        viewModel.escribirConfirmacion("Huerto123")
        viewModel.registrarse()
        assertEquals("No se pudo crear la cuenta. Intenta nuevamente.", viewModel.uiState.value.aviso)
        assertFalse(viewModel.uiState.value.procesando)
    }

    @Test
    fun tocarIngresarORegistrarseDosVecesSoloConsultaUnaVez() = runTest {
        viewModel.escribirCorreo("docente@huerto.cl")
        viewModel.escribirContrasena("Docente2026")
        dao.pausa = CompletableDeferred()
        viewModel.ingresar()
        assertTrue(viewModel.uiState.value.procesando)
        viewModel.ingresar()
        viewModel.registrarse()
        dao.pausa?.complete(Unit)
        assertEquals("USR-001", viewModel.uiState.value.cuentaActiva?.codigo)
        assertFalse(viewModel.uiState.value.procesando)
    }

    @Test
    fun siLaOperacionSeCancelaNoSeMuestraError() = runTest {
        dao.cancelar = true
        viewModel.escribirCorreo("docente@huerto.cl")
        viewModel.escribirContrasena("Docente2026")
        viewModel.ingresar()
        assertEquals("", viewModel.uiState.value.aviso)
        viewModel.cambiarModo(ModoAcceso.REGISTRARSE)
        viewModel.escribirNombre("Ana Pérez")
        viewModel.escribirCorreo("ana@huerto.cl")
        viewModel.escribirContrasena("Huerto123")
        viewModel.escribirConfirmacion("Huerto123")
        viewModel.registrarse()
        assertEquals("", viewModel.uiState.value.aviso)
        assertNull(viewModel.uiState.value.cuentaActiva)
        assertFalse(viewModel.uiState.value.procesando)
    }

    @Test
    fun recuperaLaContrasenaEnDosPasos() = runTest {
        viewModel.cambiarModo(ModoAcceso.RECUPERAR)
        viewModel.solicitarCodigo()
        assertEquals("Escribe tu correo.", viewModel.uiState.value.errorCorreo)

        viewModel.escribirCorreo("nadie@huerto.cl")
        viewModel.solicitarCodigo()
        assertEquals("No hay una cuenta con ese correo.", viewModel.uiState.value.aviso)
        assertFalse(viewModel.uiState.value.codigoEnviado)

        viewModel.escribirCorreo("sofia@huerto.cl")
        viewModel.solicitarCodigo()
        assertTrue(viewModel.uiState.value.codigoEnviado)
        assertTrue(viewModel.uiState.value.aviso.contains("123456"))

        // Paso 2: validaciones del formulario.
        viewModel.restablecerContrasena()
        assertEquals("Escribe el código que recibiste.", viewModel.uiState.value.errorCodigo)
        viewModel.escribirCodigo("12")
        viewModel.escribirContrasena("Nueva2026")
        viewModel.escribirConfirmacion("Nueva2026")
        viewModel.restablecerContrasena()
        assertEquals("El código tiene 6 dígitos.", viewModel.uiState.value.errorCodigo)

        viewModel.escribirCodigo("654321")
        viewModel.restablecerContrasena()
        assertEquals("El código no es válido o ya venció.", viewModel.uiState.value.aviso)

        viewModel.escribirCodigo("123456")
        viewModel.restablecerContrasena()
        val estado = viewModel.uiState.value
        assertEquals(ModoAcceso.INGRESAR, estado.modo)
        assertEquals("sofia@huerto.cl", estado.textoCorreo)
        assertEquals("Contraseña actualizada. Ya puedes iniciar sesión.", estado.aviso)

        viewModel.escribirContrasena("Nueva2026")
        viewModel.ingresar()
        assertEquals("USR-003", viewModel.uiState.value.cuentaActiva?.codigo)
    }

    @Test
    fun sinServidorNiCopiaLocalSeAvisaQueNoHayConexion() = runTest {
        dao.sinConexion = true
        viewModel.escribirCorreo("nuevo@huerto.cl")
        viewModel.escribirContrasena("Nuevo2026")
        viewModel.ingresar()
        assertEquals("Sin conexión con el servidor. Revisa que los microservicios estén encendidos.", viewModel.uiState.value.aviso)
        viewModel.cambiarModo(ModoAcceso.RECUPERAR)
        viewModel.escribirCorreo("mateo@huerto.cl")
        viewModel.solicitarCodigo()
        assertFalse(viewModel.uiState.value.procesando)
        viewModel.solicitarCodigo()
    }

    @Test
    fun tocarDosVecesEnviarCodigoSoloLoPideUnaVez() = runTest {
        viewModel.cambiarModo(ModoAcceso.RECUPERAR)
        viewModel.escribirCorreo("mateo@huerto.cl")
        dao.pausa = CompletableDeferred()
        viewModel.solicitarCodigo()
        viewModel.solicitarCodigo()
        viewModel.restablecerContrasena()
        dao.pausa?.complete(Unit)
        assertTrue(viewModel.uiState.value.codigoEnviado)
    }

    @Test
    fun elPerfilActualizaLaCuentaSoloConSesionIniciada() = runTest {
        viewModel.actualizarCuenta(Cuenta("USR-001", "Otro", TipoCuenta.DOCENTE))
        assertNull(viewModel.uiState.value.cuentaActiva)
        viewModel.escribirCorreo("docente@huerto.cl")
        viewModel.escribirContrasena("Docente2026")
        viewModel.ingresar()
        viewModel.actualizarCuenta(Cuenta("USR-001", "Carlos Silva", TipoCuenta.DOCENTE, "docente@huerto.cl"))
        assertEquals("Carlos Silva", viewModel.uiState.value.cuentaActiva?.nombre)
    }
}
