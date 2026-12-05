package cl.duoc.fotomotion.data

import cl.duoc.fotomotion.data.remote.*
import cl.duoc.fotomotion.data.remote.dto.*
import cl.duoc.fotomotion.domain.model.*
import org.junit.Assert.*
import org.junit.Test

// La conversión entre el JSON del servidor (DTO) y los modelos que guarda Room.
class MapeadoresApiTest {
    @Test
    fun unDtoCompletoSeConvierteEnElModelo() {
        val sector = SectorDto(4, "Invernadero", "Techado", "Patio", "EN_MANTENIMIENTO", "USR-001", "2026-09-01", "2026-09-02").aModelo()
        assertEquals(Sector(4, "Invernadero", "Techado", "Patio", EstadoSector.EN_MANTENIMIENTO, "USR-001", "2026-09-01", "2026-09-02"), sector)

        val cultivo = CultivoDto(5, "Lechuga", "Escarola", 4, "2026-09-15", "2026-10-10", "2026-12-05", 2, "EN_CRECIMIENTO", "Sombra").aModelo()
        assertEquals("Lechuga", cultivo.nombre)
        assertEquals("2026-12-05", cultivo.fechaCosecha)
        assertEquals(EstadoCultivo.EN_CRECIMIENTO, cultivo.estado)

        val tarea = TareaDto(6, "RIEGO", "Regar", 4, 5, "2026-11-01", "2026-11-25", "USR-002", "USR-001", "VALIDADA",
            "2026-11-20T10:00:00", "content://foto", "Listo", "Bien", "USR-001", "2026-11-21T09:00:00").aModelo()
        assertEquals(TipoTarea.RIEGO, tarea.tipo)
        assertEquals(5, tarea.cultivoId)
        assertEquals("2026-11-20T10:00:00", tarea.fechaEntrega)
        assertEquals("2026-11-21T09:00:00", tarea.fechaValidacion)
        assertEquals(EstadoTarea.VALIDADA, tarea.estado)

        val problema = ProblemaDto(7, 4, 5, "PLAGA_SIMULADA", "Pulgones", "2026-11-11T10:00:00", "USR-003", "content://p",
            "CERRADO", "Listo", "2026-11-12T10:00:00").aModelo()
        assertEquals(TipoProblema.PLAGA_SIMULADA, problema.tipo)
        assertEquals("2026-11-11T10:00:00", problema.fechaReporte)
        assertEquals(EstadoProblema.CERRADO, problema.estado)
    }

    @Test
    fun unDtoVacioUsaValoresPorDefecto() {
        assertEquals(Sector(), SectorDto().aModelo())
        val cultivo = CultivoDto().aModelo()
        assertEquals(0, cultivo.sectorId)
        assertEquals(1, cultivo.frecuenciaRiegoDias)
        assertEquals(EstadoCultivo.SEMBRADO, cultivo.estado)
        val tarea = TareaDto().aModelo()
        assertEquals(TipoTarea.OTRA, tarea.tipo)
        assertNull(tarea.cultivoId)
        assertEquals(EstadoTarea.PENDIENTE, tarea.estado)
        val problema = ProblemaDto().aModelo()
        assertEquals(TipoProblema.OTRO, problema.tipo)
        assertNull(problema.cultivoId)
        // Un estado que la app no conoce (por ejemplo ATRASADA del backend) se lee como Pendiente.
        assertEquals(EstadoTarea.PENDIENTE, TareaDto(estado = "ATRASADA").aModelo().estado)
    }

    @Test
    fun elModeloSeEnviaSinIdNuevoNiTextosVacios() {
        val nuevo = Sector(nombre = "Bancal", ubicacion = "Patio").aDto()
        assertNull(nuevo.id)
        assertNull(nuevo.descripcion)
        assertNull(nuevo.fechaCreacion)
        assertEquals("EN_USO", nuevo.estado)
        assertEquals(8L, Sector(id = 8, nombre = "X", descripcion = "Y", fechaCreacion = "2026-01-01").aDto().id)

        val cultivo = Cultivo(id = 3, nombre = "Papa", sectorId = 2, fechaSiembra = "2026-09-01", fechaTrasplante = " ",
            frecuenciaRiegoDias = 4, observaciones = "").aDto()
        assertEquals("Papa", cultivo.nombreComun)
        assertEquals(2L, cultivo.sectorId)
        assertNull(cultivo.fechaTrasplante)
        assertNull(cultivo.fechaEstimadaCosecha)
        assertNull(cultivo.observaciones)

        val tarea = Tarea(sectorId = 2, cultivoId = 3, descripcion = "Regar", fechaProgramada = "2026-11-30",
            responsableId = "USR-002", creadorId = "").aDto()
        assertNull(tarea.id)
        assertEquals(3L, tarea.cultivoId)
        assertNull(tarea.creadorId)
        assertNull(Tarea(sectorId = 1).aDto().cultivoId)

        val problema = Problema(sectorId = 2, cultivoId = null, descripcion = "Fuga", autorId = "USR-002", fotografia = "").aDto()
        assertNull(problema.cultivoId)
        assertNull(problema.fotografia)
        assertEquals(9L, Problema(id = 9, sectorId = 2, cultivoId = 4).aDto().id)
        assertEquals(4L, Problema(id = 9, sectorId = 2, cultivoId = 4).aDto().cultivoId)
    }

    @Test
    fun convierteUsuariosYClima() {
        assertEquals(Cuenta("USR-005", "Ana", TipoCuenta.ADMINISTRADOR, "admin@huerto.cl"),
            UsuarioDto(5, "USR-005", "Ana", "admin@huerto.cl", "ADMINISTRADOR").aCuenta())
        // Sin código, se arma desde el ID.
        assertEquals("USR-007", UsuarioDto(id = 7).aCuenta().codigo)
        assertEquals(Cuenta("USR-000", "", TipoCuenta.ALUMNO, ""), UsuarioDto().aCuenta())

        assertNull(ClimaDto().aModelo("Patio"))
        val clima = ClimaDto(ClimaActualDto("2026-11-11T10:00", 18.5, 70, 0.4, 9.0, 61)).aModelo("Patio")
        assertEquals(Clima("Patio", 18.5, 70, 0.4, 9.0, 61, "2026-11-11T10:00"), clima)
        val vacio = ClimaDto(ClimaActualDto()).aModelo("Patio")
        assertEquals(Clima("Patio", 0.0, 0, 0.0, 0.0, -1, ""), vacio)
    }

    @Test
    fun leeElMensajeDeErrorDelServidor() {
        assertEquals("El sector está fuera de uso.", leerMensaje("{\"status\":409,\"mensaje\":\"El sector está fuera de uso.\"}"))
        assertNull(leerMensaje("{\"status\":500}"))
        assertNull(leerMensaje(null))
    }
}
