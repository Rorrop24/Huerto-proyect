package cl.duoc.fotomotion.data

import cl.duoc.fotomotion.domain.model.EstadoTarea
import cl.duoc.fotomotion.domain.error.SinConexion
import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.model.Tarea
import cl.duoc.fotomotion.domain.model.Sector
import cl.duoc.fotomotion.domain.model.Problema
import cl.duoc.fotomotion.domain.model.EstadoProblema
import cl.duoc.fotomotion.domain.model.Cultivo
import cl.duoc.fotomotion.prueba.HuertoDaoEnMemoria
import cl.duoc.fotomotion.prueba.Datos
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class RepositorioHuertoTest {
    private val dao = HuertoDaoEnMemoria()
    private val repositorio = Datos.repositorio(dao)

    @Test
    fun protegeLasRelacionesAlBorrar() = runTest {
        repositorio.registrarSector(Sector(nombre = "Invernadero"))
        val sector = repositorio.leerSectores().first().single()
        repositorio.registrarCultivo(Cultivo(sectorId = sector.id, frecuenciaRiegoDias = 2))
        val cultivo = repositorio.leerCultivos().first().single()
        repositorio.registrarTarea(Tarea(sectorId = sector.id, cultivoId = cultivo.id))
        val tarea = repositorio.leerTareas().first().single()

        assertFalse(repositorio.eliminarSector(sector))
        assertFalse(repositorio.eliminarCultivo(cultivo))
        repositorio.actualizarTarea(tarea.copy(descripcion = "Regar"))
        assertEquals("Regar", repositorio.leerTareas().first().single().descripcion)
        repositorio.eliminarTarea(tarea)
        assertTrue(repositorio.eliminarCultivo(cultivo))
        assertTrue(repositorio.eliminarSector(sector))
        repositorio.actualizarSector(sector)
        repositorio.actualizarCultivo(cultivo)
    }

    @Test
    fun reportaYDaSeguimientoAProblemas() = runTest {
        repositorio.registrarProblema(Problema(sectorId = 1, descripcion = "Plaga"))
        val problema = repositorio.leerProblemas().first().single()
        assertEquals(EstadoProblema.INFORMADO, problema.estado)
        repositorio.darSeguimiento(problema, EstadoProblema.ATENDIDO, "Se aplicó tratamiento")
        val atendido = repositorio.leerProblemas().first().single()
        assertEquals(EstadoProblema.ATENDIDO, atendido.estado)
        assertEquals("Se aplicó tratamiento", atendido.comentarioDocente)
        assertEquals("2026-11-11T10:30:00", atendido.fechaCierre)
    }

    @Test
    fun unSectorConTareasPeroSinCultivosTampocoSeBorra() = runTest {
        repositorio.registrarSector(Sector(nombre = "Compostera"))
        val sector = repositorio.leerSectores().first().single()
        repositorio.registrarTarea(Tarea(sectorId = sector.id))
        assertFalse(repositorio.eliminarSector(sector))
    }

    @Test
    fun sincronizaCadaListaConLoQueTieneElServidor() = runTest {
        dao.sectores.value = listOf(Sector(id = 1, nombre = "Invernadero"))
        dao.cultivos.value = listOf(Cultivo(id = 2, nombre = "Lechuga", sectorId = 1, frecuenciaRiegoDias = 2))
        dao.tareas.value = listOf(Tarea(id = 3, descripcion = "Regar", sectorId = 1))
        dao.problemas.value = listOf(Problema(id = 4, sectorId = 1, descripcion = "Fuga"))
        repositorio.sincronizarSectores()
        repositorio.sincronizarCultivos()
        repositorio.sincronizarTareas()
        repositorio.sincronizarProblemas()
        assertEquals("Invernadero", repositorio.leerSectores().first().single().nombre)
        assertEquals("Lechuga", repositorio.leerCultivos().first().single().nombre)
        assertEquals("Regar", repositorio.leerTareas().first().single().descripcion)
        assertEquals("Fuga", repositorio.leerProblemas().first().single().descripcion)
    }

    @Test
    fun sinConexionNoSeGuardaNadaYSeAvisaConUnErrorPropio() = runTest {
        dao.sinConexion = true
        try {
            repositorio.registrarSector(Sector(nombre = "Bancal"))
            fail("Debía lanzar SinConexion")
        } catch (error: SinConexion) {
            assertTrue(dao.sectores.value.isEmpty())
        }
        try {
            repositorio.sincronizarTareas()
            fail("Debía lanzar SinConexion")
        } catch (_: SinConexion) { }
    }

    @Test
    fun entregaYRevisionPasanPorLasReglasDelServidor() = runTest {
        repositorio.registrarSector(Sector(nombre = "Invernadero"))
        val sector = repositorio.leerSectores().first().single()
        repositorio.registrarCultivo(Cultivo(nombre = "Lechuga", sectorId = sector.id, frecuenciaRiegoDias = 2))
        val cultivo = repositorio.leerCultivos().first().single()
        repositorio.actualizarCultivo(cultivo.copy(nombre = "Lechuga escarola"))
        assertEquals("Lechuga escarola", repositorio.leerCultivos().first().single().nombre)
        repositorio.actualizarSector(sector.copy(nombre = "Invernadero norte"))
        assertEquals("Invernadero norte", repositorio.leerSectores().first().single().nombre)

        repositorio.registrarTarea(Tarea(descripcion = "Regar", sectorId = sector.id, cultivoId = cultivo.id, responsableId = "USR-002"))
        val tarea = repositorio.leerTareas().first().single()
        assertEquals(EstadoTarea.PENDIENTE, tarea.estado)
        // Otro estudiante no puede entregarla (403 del servidor).
        try {
            repositorio.entregarTarea(tarea, "content://foto", "Hecho", "USR-003")
            fail("Debía rechazarse")
        } catch (rechazo: RechazoServidor) { assertEquals(403, rechazo.codigoHttp) }
        // Una tarea sin entregar no se puede revisar (409).
        try {
            repositorio.revisarTarea(tarea, true, "Bien", "USR-001")
            fail("Debía rechazarse")
        } catch (rechazo: RechazoServidor) { assertEquals(409, rechazo.codigoHttp) }

        repositorio.entregarTarea(tarea, "content://foto", "Hecho", "USR-002")
        assertEquals(EstadoTarea.PENDIENTE_DE_VALIDACION, repositorio.leerTareas().first().single().estado)
        try {
            repositorio.entregarTarea(repositorio.leerTareas().first().single(), "content://foto", "Otra vez", "USR-002")
            fail("Debía rechazarse")
        } catch (rechazo: RechazoServidor) { assertEquals(409, rechazo.codigoHttp) }
        repositorio.revisarTarea(tarea, true, "Bien hecho", "USR-001")
        assertEquals(EstadoTarea.VALIDADA, repositorio.leerTareas().first().single().estado)
        assertFalse(repositorio.eliminarCultivo(cultivo))
    }

    @Test
    fun elSeguimientoDeUnProblemaInexistenteSeRechaza() = runTest {
        try {
            repositorio.darSeguimiento(Problema(id = 99, sectorId = 1), cl.duoc.fotomotion.domain.model.EstadoProblema.CERRADO, "")
            fail("Debía rechazarse")
        } catch (rechazo: RechazoServidor) { assertEquals("Problema no encontrado.", rechazo.message) }
    }
}
