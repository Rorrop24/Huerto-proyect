package cl.duoc.fotomotion.data.repository

import cl.duoc.fotomotion.data.local.HuertoDao
import cl.duoc.fotomotion.data.remote.HuertoApi
import cl.duoc.fotomotion.data.remote.aDto
import cl.duoc.fotomotion.data.remote.aModelo
import cl.duoc.fotomotion.data.remote.dto.EntregaTareaDto
import cl.duoc.fotomotion.data.remote.dto.RevisionTareaDto
import cl.duoc.fotomotion.data.remote.dto.SeguimientoProblemaDto
import cl.duoc.fotomotion.data.remote.llamarServidor
import cl.duoc.fotomotion.domain.model.Cultivo
import cl.duoc.fotomotion.domain.model.EstadoProblema
import cl.duoc.fotomotion.domain.model.Problema
import cl.duoc.fotomotion.domain.model.Sector
import cl.duoc.fotomotion.domain.model.Tarea

// Datos del huerto: sectores, cultivos, tareas y problemas.
//
// Almacenamiento externo (microservicio ms-huerto + MySQL): es la fuente oficial, compartida por todos los usuarios.
// Almacenamiento local (Room): copia en el teléfono. Las pantallas siempre leen de Room, así se ven los datos
// aunque no haya conexión. Cada escritura va primero al servidor y, si responde bien, se guarda su respuesta en Room.
// Si no hay conexión, la escritura falla con SinConexion y la pantalla muestra el aviso.
class RepositorioHuerto(private val dao: HuertoDao, private val api: HuertoApi) {
    // ---------- Sectores ----------
    fun leerSectores() = dao.observarSectores()

    suspend fun sincronizarSectores() {
        val delServidor = llamarServidor { api.listarSectores() }.map { dto -> dto.aModelo() }
        dao.borrarSectores()
        dao.guardarSectores(delServidor)
    }

    suspend fun registrarSector(sector: Sector) {
        dao.agregarSector(llamarServidor { api.crearSector(sector.aDto()) }.aModelo())
    }

    suspend fun actualizarSector(sector: Sector) {
        dao.agregarSector(llamarServidor { api.actualizarSector(sector.id.toLong(), sector.aDto()) }.aModelo())
    }

    // Devuelve false si el sector tiene cultivos o tareas (no se puede borrar).
    suspend fun eliminarSector(sector: Sector): Boolean {
        if (dao.contarCultivosDeSector(sector.id) > 0 || dao.contarTareasDeSector(sector.id) > 0) return false
        llamarServidor { api.eliminarSector(sector.id.toLong()) }
        dao.eliminarSector(sector)
        return true
    }

    // ---------- Cultivos ----------
    fun leerCultivos() = dao.observarCultivos()

    suspend fun sincronizarCultivos() {
        val delServidor = llamarServidor { api.listarCultivos() }.map { dto -> dto.aModelo() }
        dao.borrarCultivos()
        dao.guardarCultivos(delServidor)
    }

    suspend fun registrarCultivo(cultivo: Cultivo) {
        dao.agregarCultivo(llamarServidor { api.crearCultivo(cultivo.aDto()) }.aModelo())
    }

    suspend fun actualizarCultivo(cultivo: Cultivo) {
        dao.agregarCultivo(llamarServidor { api.actualizarCultivo(cultivo.id.toLong(), cultivo.aDto()) }.aModelo())
    }

    // Devuelve false si el cultivo tiene tareas (no se puede borrar).
    suspend fun eliminarCultivo(cultivo: Cultivo): Boolean {
        if (dao.contarTareasDeCultivo(cultivo.id) > 0) return false
        llamarServidor { api.eliminarCultivo(cultivo.id.toLong()) }
        dao.eliminarCultivo(cultivo)
        return true
    }

    // ---------- Tareas ----------
    fun leerTareas() = dao.observarTareas()

    suspend fun sincronizarTareas() {
        val delServidor = llamarServidor { api.listarTareas() }.map { dto -> dto.aModelo() }
        dao.borrarTareas()
        dao.guardarTareas(delServidor)
    }

    suspend fun registrarTarea(tarea: Tarea) {
        dao.agregarTarea(llamarServidor { api.crearTarea(tarea.aDto()) }.aModelo())
    }

    suspend fun actualizarTarea(tarea: Tarea) {
        dao.agregarTarea(llamarServidor { api.actualizarTarea(tarea.id.toLong(), tarea.aDto()) }.aModelo())
    }

    // El estudiante entrega la evidencia (foto y comentario).
    suspend fun entregarTarea(tarea: Tarea, fotografia: String, comentario: String, estudianteId: String) {
        val entrega = EntregaTareaDto(fotografia, comentario, estudianteId)
        dao.agregarTarea(llamarServidor { api.entregarTarea(tarea.id.toLong(), entrega) }.aModelo())
    }

    // El docente aprueba o rechaza la entrega.
    suspend fun revisarTarea(tarea: Tarea, aprobada: Boolean, comentario: String, docenteId: String) {
        val revision = RevisionTareaDto(aprobada, comentario, docenteId)
        dao.agregarTarea(llamarServidor { api.revisarTarea(tarea.id.toLong(), revision) }.aModelo())
    }

    suspend fun eliminarTarea(tarea: Tarea) {
        llamarServidor { api.eliminarTarea(tarea.id.toLong()) }
        dao.eliminarTarea(tarea)
    }

    // ---------- Problemas ----------
    fun leerProblemas() = dao.observarProblemas()

    suspend fun sincronizarProblemas() {
        val delServidor = llamarServidor { api.listarProblemas() }.map { dto -> dto.aModelo() }
        dao.borrarProblemas()
        dao.guardarProblemas(delServidor)
    }

    suspend fun registrarProblema(problema: Problema) {
        dao.agregarProblema(llamarServidor { api.reportarProblema(problema.aDto()) }.aModelo())
    }

    // Cambia el estado del reporte y deja un comentario.
    suspend fun darSeguimiento(problema: Problema, estado: EstadoProblema, comentario: String) {
        val seguimiento = SeguimientoProblemaDto(estado.name, comentario)
        dao.agregarProblema(llamarServidor { api.seguimientoProblema(problema.id.toLong(), seguimiento) }.aModelo())
    }
}
