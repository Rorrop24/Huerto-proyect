package cl.duoc.fotomotion.data

import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.error.SinConexion
import cl.duoc.fotomotion.domain.model.TipoCuenta
import cl.duoc.fotomotion.prueba.Datos
import cl.duoc.fotomotion.prueba.HuertoDaoEnMemoria
import cl.duoc.fotomotion.prueba.UsuariosApiEnMemoria
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class RepositorioCuentasTest {
    private val dao = HuertoDaoEnMemoria()
    private val servidor = UsuariosApiEnMemoria(dao)
    private val repositorioCuentas = Datos.repositorioCuentas(dao, servidor)

    @Test
    fun ingresaConElServidorYGuardaUnaCopiaLocal() = runTest {
        assertEquals("USR-004", repositorioCuentas.ingresar(" Diego@Huerto.cl ", "Diego2026")?.codigo)
        assertNull(repositorioCuentas.ingresar("nadie@huerto.cl", "Diego2026"))
        assertNull(repositorioCuentas.ingresar("diego@huerto.cl", "Otra2026"))
        // La copia local guarda el hash, nunca la contraseña.
        val local = dao.buscarUsuarioPorCorreo("diego@huerto.cl")
        assertNotNull(local)
        assertNotEquals("Diego2026", local?.hashContrasena)
    }

    @Test
    fun sinConexionIngresaConLaCopiaLocal() = runTest {
        dao.agregarCuentasDemo()
        dao.sinConexion = true
        assertEquals("USR-002", repositorioCuentas.ingresar("mateo@huerto.cl", "Mateo2026")?.codigo)
        assertNull(repositorioCuentas.ingresar("mateo@huerto.cl", "Otra2026"))
        // Un correo que no está en el teléfono no se puede comprobar sin conexión.
        try {
            repositorioCuentas.ingresar("nuevo@huerto.cl", "Nuevo2026")
            fail("Debía lanzar SinConexion")
        } catch (_: SinConexion) { }
    }

    @Test
    fun unaCuentaSinHashLocalNoPuedeEntrarSinConexion() = runTest {
        servidor.cuentas.removeAll { cuenta -> cuenta.id > 2 }
        repositorioCuentas.sincronizarUsuarios() // copia sin contraseña
        dao.sinConexion = true
        try {
            repositorioCuentas.ingresar("docente@huerto.cl", "Docente2026")
            fail("Debía lanzar SinConexion")
        } catch (_: SinConexion) { }
    }

    @Test
    fun unErrorDelServidorDistintoAlLoginSeInforma() = runTest {
        servidor.rechazoForzado = RechazoServidor(500, "Error interno del servidor.")
        try {
            repositorioCuentas.ingresar("mateo@huerto.cl", "Mateo2026")
            fail("Debía lanzar el rechazo")
        } catch (rechazo: RechazoServidor) { assertEquals(500, rechazo.codigoHttp) }
        try {
            repositorioCuentas.registrarEstudiante("Ana", "ana@huerto.cl", "Huerto123")
            fail("Debía lanzar el rechazo")
        } catch (rechazo: RechazoServidor) { assertEquals(500, rechazo.codigoHttp) }
    }

    @Test
    fun registraEstudiantesSinRepetirCorreo() = runTest {
        val cuenta = repositorioCuentas.registrarEstudiante(" Ana Pérez ", "Ana@Huerto.cl", "Huerto123")
        assertEquals("Ana Pérez", cuenta?.nombre)
        assertEquals(TipoCuenta.ALUMNO, cuenta?.tipo)
        assertNull(repositorioCuentas.registrarEstudiante("Otra Ana", "ana@huerto.cl", "Huerto456"))
        assertEquals(cuenta, repositorioCuentas.ingresar("ana@huerto.cl", "Huerto123"))
        assertNotEquals("Huerto123", dao.buscarUsuarioPorCorreo("ana@huerto.cl")?.hashContrasena)
    }

    @Test
    fun sincronizaUsuariosSinPerderLosHashesYBorraLosEliminados() = runTest {
        repositorioCuentas.ingresar("mateo@huerto.cl", "Mateo2026")
        val hashMateo = dao.buscarUsuarioPorCorreo("mateo@huerto.cl")?.hashContrasena
        servidor.cuentas.removeAll { cuenta -> cuenta.correo == "diego@huerto.cl" }
        repositorioCuentas.sincronizarUsuarios()
        assertEquals(5, repositorioCuentas.leerUsuarios().first().size)
        assertEquals(2, repositorioCuentas.leerEstudiantes().first().size)
        assertEquals(hashMateo, dao.buscarUsuarioPorCorreo("mateo@huerto.cl")?.hashContrasena)
        assertEquals("", dao.buscarUsuarioPorCorreo("sofia@huerto.cl")?.hashContrasena)
    }

    @Test
    fun actualizaElPerfilYLaContrasena() = runTest {
        val mateo = repositorioCuentas.ingresar("mateo@huerto.cl", "Mateo2026")!!
        val actualizado = repositorioCuentas.actualizarPerfil(mateo, " Mateo R. ", "MATEO.R@huerto.cl")
        assertEquals("Mateo R.", actualizado.nombre)
        assertEquals("mateo.r@huerto.cl", actualizado.correo)
        assertNotNull(dao.buscarUsuarioPorCorreo("mateo.r@huerto.cl")?.hashContrasena?.ifBlank { null })

        try {
            repositorioCuentas.cambiarContrasena(actualizado, "Mala2026", "Nueva2026")
            fail("Debía rechazarse")
        } catch (rechazo: RechazoServidor) { assertEquals("La contraseña actual no es correcta.", rechazo.message) }
        repositorioCuentas.cambiarContrasena(actualizado, "Mateo2026", "Nueva2026")
        assertEquals(actualizado, repositorioCuentas.ingresar("mateo.r@huerto.cl", "Nueva2026"))

        // Un perfil que nunca tuvo copia local también se puede actualizar.
        val sofia = Datos.sofia
        assertEquals("Sofía M.", repositorioCuentas.actualizarPerfil(sofia, "Sofía M.", "sofia@huerto.cl").nombre)
    }

    @Test
    fun recuperaLaContrasenaConElCodigo() = runTest {
        val solicitud = repositorioCuentas.solicitarRecuperacion(" SOFIA@huerto.cl ")
        assertEquals("123456", solicitud.codigoDemo)
        assertEquals("Te enviamos un código de 6 dígitos.", solicitud.mensaje)
        try {
            repositorioCuentas.restablecerContrasena("sofia@huerto.cl", "000000", "Nueva2026")
            fail("Debía rechazarse")
        } catch (rechazo: RechazoServidor) { assertEquals(400, rechazo.codigoHttp) }
        val cuenta = repositorioCuentas.restablecerContrasena("sofia@huerto.cl", " 123456 ", "Nueva2026")
        assertEquals("USR-003", cuenta.codigo)
        assertEquals(cuenta, repositorioCuentas.ingresar("sofia@huerto.cl", "Nueva2026"))
    }

    @Test
    fun elAdministradorCambiaRolesYEliminaCuentas() = runTest {
        repositorioCuentas.sincronizarUsuarios()
        val diego = repositorioCuentas.leerUsuarios().first().single { cuenta -> cuenta.correo == "diego@huerto.cl" }
        repositorioCuentas.cambiarRol(diego, TipoCuenta.ENCARGADO)
        assertEquals(TipoCuenta.ENCARGADO, dao.buscarUsuarioPorCorreo("diego@huerto.cl")?.rol)
        repositorioCuentas.eliminarUsuario(diego)
        assertNull(dao.buscarUsuarioPorCorreo("diego@huerto.cl"))
        assertTrue(servidor.cuentas.none { cuenta -> cuenta.correo == "diego@huerto.cl" })
    }
}
