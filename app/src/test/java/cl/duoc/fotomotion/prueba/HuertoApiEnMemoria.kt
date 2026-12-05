package cl.duoc.fotomotion.prueba

import cl.duoc.fotomotion.data.remote.HuertoApi
import cl.duoc.fotomotion.data.remote.aModelo
import cl.duoc.fotomotion.data.remote.dto.*
import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.model.*
import java.io.IOException
import java.time.LocalDate

// Microservicio del huerto falso para las pruebas: aplica las mismas reglas que backend/ms-huerto.
// Su "base de datos" son las listas del DAO en memoria: así lo que guarda el servidor es lo mismo que ve la app.
class HuertoApiEnMemoria(private val dao: HuertoDaoEnMemoria) : HuertoApi {
    private val hoy = LocalDate.of(2026, 11, 11).toString()
    private val ahora = "2026-11-11T10:30:00"

    // Antes de cada respuesta: la pausa, la cancelación, la falla o la falta de conexión que pida la prueba.
    private suspend fun responder() {
        dao.simularBase()
        if (dao.sinConexion) throw IOException("Sin red")
    }

    // ---------- Sectores ----------
    override suspend fun listarSectores(): List<SectorDto> { responder(); return dao.sectores.value.map { it.comoRespuesta() } }
    override suspend fun crearSector(sector: SectorDto): SectorDto {
        responder()
        return sector.aModelo().copy(id = dao.nuevoId(), fechaCreacion = hoy, fechaActualizacion = hoy).comoRespuesta()
    }
    override suspend fun actualizarSector(id: Long, sector: SectorDto): SectorDto {
        responder()
        return sector.aModelo().copy(id = id.toInt(), fechaActualizacion = hoy).comoRespuesta()
    }
    override suspend fun eliminarSector(id: Long) { responder() }

    // ---------- Cultivos ----------
    override suspend fun listarCultivos(): List<CultivoDto> { responder(); return dao.cultivos.value.map { it.comoRespuesta() } }
    override suspend fun crearCultivo(cultivo: CultivoDto): CultivoDto { responder(); return cultivo.copy(id = dao.nuevoId().toLong()) }
    override suspend fun actualizarCultivo(id: Long, cultivo: CultivoDto): CultivoDto { responder(); return cultivo.copy(id = id) }
    override suspend fun eliminarCultivo(id: Long) { responder() }

    // ---------- Tareas ----------
    override suspend fun listarTareas(): List<TareaDto> { responder(); return dao.tareas.value.map { it.comoRespuesta() } }
    override suspend fun crearTarea(tarea: TareaDto): TareaDto {
        responder()
        return tarea.aModelo().copy(id = dao.nuevoId(), estado = EstadoTarea.PENDIENTE, fechaCreacion = hoy).comoRespuesta()
    }
    // La edición del docente no cambia el estado ni la evidencia ya entregada.
    override suspend fun actualizarTarea(id: Long, tarea: TareaDto): TareaDto {
        responder()
        val actual = buscarTarea(id)
        val datos = tarea.aModelo()
        return actual.copy(descripcion = datos.descripcion, tipo = datos.tipo, sectorId = datos.sectorId, cultivoId = datos.cultivoId,
            fechaProgramada = datos.fechaProgramada, responsableId = datos.responsableId).comoRespuesta()
    }
    override suspend fun entregarTarea(id: Long, entrega: EntregaTareaDto): TareaDto {
        responder()
        val actual = buscarTarea(id)
        if (!actual.estado.admiteEntrega) throw RechazoServidor(409, "La tarea no se puede entregar en su estado actual.")
        if (actual.responsableId != entrega.estudianteId) throw RechazoServidor(403, "Solo el estudiante asignado puede entregar esta tarea.")
        return actual.copy(estado = EstadoTarea.PENDIENTE_DE_VALIDACION, fotografia = entrega.fotografia,
            comentarioEstudiante = entrega.comentario, fechaEntrega = ahora, comentarioDocente = null,
            validadorId = null, fechaValidacion = null).comoRespuesta()
    }
    override suspend fun revisarTarea(id: Long, revision: RevisionTareaDto): TareaDto {
        responder()
        val actual = buscarTarea(id)
        if (actual.estado != EstadoTarea.PENDIENTE_DE_VALIDACION) throw RechazoServidor(409, "Solo se pueden revisar tareas pendientes de validación.")
        return actual.copy(estado = if (revision.aprobada) EstadoTarea.VALIDADA else EstadoTarea.RECHAZADA,
            comentarioDocente = revision.comentario, validadorId = revision.docenteId, fechaValidacion = ahora).comoRespuesta()
    }
    override suspend fun eliminarTarea(id: Long) { responder() }

    // ---------- Problemas ----------
    override suspend fun listarProblemas(): List<ProblemaDto> { responder(); return dao.problemas.value.map { it.comoRespuesta() } }
    override suspend fun reportarProblema(problema: ProblemaDto): ProblemaDto {
        responder()
        return problema.aModelo().copy(id = dao.nuevoId(), estado = EstadoProblema.INFORMADO, fechaReporte = ahora).comoRespuesta()
    }
    // Igual que el backend: la fecha de cierre se guarda la primera vez que el problema queda resuelto.
    override suspend fun seguimientoProblema(id: Long, seguimiento: SeguimientoProblemaDto): ProblemaDto {
        responder()
        val actual = dao.problemas.value.find { problema -> problema.id == id.toInt() }
            ?: throw RechazoServidor(404, "Problema no encontrado.")
        val estado = EstadoProblema.desde(seguimiento.estado)
        val cierre = if (!estado.resuelto) null else actual.fechaCierre ?: ahora
        return actual.copy(estado = estado, comentarioDocente = seguimiento.comentario.ifBlank { null }, fechaCierre = cierre).comoRespuesta()
    }

    private fun buscarTarea(id: Long) = dao.tareas.value.find { tarea -> tarea.id == id.toInt() }
        ?: throw RechazoServidor(404, "Tarea no encontrada.")
}

// Respuestas completas del servidor (con todos los campos, también los que la app no envía).
fun Sector.comoRespuesta() = SectorDto(id.toLong(), nombre, descripcion, ubicacion, estado.name, responsableId, fechaCreacion, fechaActualizacion)
fun Cultivo.comoRespuesta() = CultivoDto(id.toLong(), nombre, descripcion, sectorId.toLong(), fechaSiembra, fechaTrasplante,
    fechaCosecha, frecuenciaRiegoDias, estado.name, observaciones)
fun Tarea.comoRespuesta() = TareaDto(id.toLong(), tipo.name, descripcion, sectorId.toLong(), cultivoId?.toLong(), fechaCreacion,
    fechaProgramada, responsableId, creadorId, estado.name, fechaEntrega, fotografia, comentarioEstudiante, comentarioDocente,
    validadorId, fechaValidacion)
fun Problema.comoRespuesta() = ProblemaDto(id.toLong(), sectorId.toLong(), cultivoId?.toLong(), tipo.name, descripcion, fechaReporte,
    autorId, fotografia, estado.name, comentarioDocente, fechaCierre)
