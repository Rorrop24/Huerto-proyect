package cl.duoc.fotomotion.data.remote.dto

// DTO = objetos que viajan en JSON entre la app y el microservicio del huerto.
// Tienen los mismos nombres de campo que las entidades del backend (por eso Cultivo usa "nombreComun").
// Todos los campos aceptan null porque el servidor puede omitirlos.

data class SectorDto(
    val id: Long? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val ubicacion: String? = null,
    val estado: String? = null,
    val responsableId: String? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

data class CultivoDto(
    val id: Long? = null,
    val nombreComun: String? = null,
    val descripcion: String? = null,
    val sectorId: Long? = null,
    val fechaSiembra: String? = null,
    val fechaTrasplante: String? = null,
    val fechaEstimadaCosecha: String? = null,
    val frecuenciaRiegoDias: Int? = null,
    val estado: String? = null,
    val observaciones: String? = null
)

data class TareaDto(
    val id: Long? = null,
    val tipo: String? = null,
    val descripcion: String? = null,
    val sectorId: Long? = null,
    val cultivoId: Long? = null,
    val fechaCreacion: String? = null,
    val fechaProgramada: String? = null,
    val responsableId: String? = null,
    val creadorId: String? = null,
    val estado: String? = null,
    val fechaHoraRealizacion: String? = null,
    val fotografia: String? = null,
    val comentarioEstudiante: String? = null,
    val comentarioDocente: String? = null,
    val validadorId: String? = null,
    val fechaHoraValidacion: String? = null
)

data class ProblemaDto(
    val id: Long? = null,
    val sectorId: Long? = null,
    val cultivoId: Long? = null,
    val tipo: String? = null,
    val descripcion: String? = null,
    val fechaHoraReporte: String? = null,
    val autorId: String? = null,
    val fotografia: String? = null,
    val estado: String? = null,
    val comentarioDocente: String? = null,
    val fechaCierre: String? = null
)

// Lo que envía el estudiante al entregar una tarea.
data class EntregaTareaDto(val fotografia: String, val comentario: String, val estudianteId: String)

// Lo que envía el docente al aprobar o rechazar una entrega.
data class RevisionTareaDto(val aprobada: Boolean, val comentario: String, val docenteId: String)

// Lo que se envía al dar seguimiento a un problema.
data class SeguimientoProblemaDto(val estado: String, val comentario: String)
