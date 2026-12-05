package cl.duoc.fotomotion.data.remote

import cl.duoc.fotomotion.data.remote.dto.*
import cl.duoc.fotomotion.domain.model.*

// Convierte los DTO del servidor en los modelos de la app (los que guarda Room) y al revés.
// El servidor usa ID Long y la app Int; las fechas viajan como texto "AAAA-MM-DD".

private fun Int.comoIdServidor(): Long? = if (this > 0) toLong() else null
private fun String?.oNulo(): String? = this?.ifBlank { null }

fun SectorDto.aModelo() = Sector(id = id?.toInt() ?: 0, nombre = nombre.orEmpty(), descripcion = descripcion.orEmpty(),
    ubicacion = ubicacion.orEmpty(), estado = EstadoSector.desde(estado.orEmpty()), responsableId = responsableId.orEmpty(),
    fechaCreacion = fechaCreacion.orEmpty(), fechaActualizacion = fechaActualizacion.orEmpty())

fun Sector.aDto() = SectorDto(id = id.comoIdServidor(), nombre = nombre, descripcion = descripcion.oNulo(), ubicacion = ubicacion,
    estado = estado.name, responsableId = responsableId.oNulo(), fechaCreacion = fechaCreacion.oNulo(),
    fechaActualizacion = fechaActualizacion.oNulo())

fun CultivoDto.aModelo() = Cultivo(id = id?.toInt() ?: 0, nombre = nombreComun.orEmpty(), descripcion = descripcion.orEmpty(),
    sectorId = sectorId?.toInt() ?: 0, fechaSiembra = fechaSiembra, fechaTrasplante = fechaTrasplante,
    fechaCosecha = fechaEstimadaCosecha, frecuenciaRiegoDias = frecuenciaRiegoDias ?: 1,
    estado = EstadoCultivo.desde(estado.orEmpty()), observaciones = observaciones.orEmpty())

fun Cultivo.aDto() = CultivoDto(id = id.comoIdServidor(), nombreComun = nombre, descripcion = descripcion.oNulo(),
    sectorId = sectorId.toLong(), fechaSiembra = fechaSiembra.oNulo(), fechaTrasplante = fechaTrasplante.oNulo(),
    fechaEstimadaCosecha = fechaCosecha.oNulo(), frecuenciaRiegoDias = frecuenciaRiegoDias, estado = estado.name,
    observaciones = observaciones.oNulo())

fun TareaDto.aModelo() = Tarea(id = id?.toInt() ?: 0, tipo = TipoTarea.desde(tipo.orEmpty()), descripcion = descripcion.orEmpty(),
    sectorId = sectorId?.toInt() ?: 0, cultivoId = cultivoId?.toInt(), fechaCreacion = fechaCreacion.orEmpty(),
    fechaProgramada = fechaProgramada.orEmpty(), responsableId = responsableId.orEmpty(), creadorId = creadorId.orEmpty(),
    estado = EstadoTarea.desde(estado.orEmpty()), fechaEntrega = fechaHoraRealizacion, fotografia = fotografia,
    comentarioEstudiante = comentarioEstudiante, comentarioDocente = comentarioDocente, validadorId = validadorId,
    fechaValidacion = fechaHoraValidacion)

fun Tarea.aDto() = TareaDto(id = id.comoIdServidor(), tipo = tipo.name, descripcion = descripcion, sectorId = sectorId.toLong(),
    cultivoId = cultivoId?.toLong(), fechaCreacion = fechaCreacion.oNulo(), fechaProgramada = fechaProgramada,
    responsableId = responsableId.oNulo(), creadorId = creadorId.oNulo(), estado = estado.name)

fun ProblemaDto.aModelo() = Problema(id = id?.toInt() ?: 0, sectorId = sectorId?.toInt() ?: 0, cultivoId = cultivoId?.toInt(),
    tipo = TipoProblema.desde(tipo.orEmpty()), descripcion = descripcion.orEmpty(), fechaReporte = fechaHoraReporte.orEmpty(),
    autorId = autorId.orEmpty(), fotografia = fotografia, estado = EstadoProblema.desde(estado.orEmpty()),
    comentarioDocente = comentarioDocente, fechaCierre = fechaCierre)

fun Problema.aDto() = ProblemaDto(id = id.comoIdServidor(), sectorId = sectorId.toLong(), cultivoId = cultivoId?.toLong(),
    tipo = tipo.name, descripcion = descripcion, autorId = autorId.oNulo(), fotografia = fotografia.oNulo(), estado = estado.name)

fun UsuarioDto.aCuenta() = Cuenta(codigo = codigo ?: Usuario.codigoParaId(id?.toInt() ?: 0), nombre = nombre.orEmpty(),
    tipo = TipoCuenta.desde(rol.orEmpty()), correo = correo.orEmpty())

fun ClimaDto.aModelo(lugar: String): Clima? = actual?.let { datos ->
    Clima(lugar = lugar, temperatura = datos.temperatura ?: 0.0, humedad = datos.humedad ?: 0,
        precipitacion = datos.precipitacion ?: 0.0, viento = datos.viento ?: 0.0, codigoTiempo = datos.codigoTiempo ?: -1,
        hora = datos.hora.orEmpty())
}
