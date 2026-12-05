package cl.duoc.fotomotion.domain.model

// Privilegios de cada rol, usando herencia y polimorfismo:
// - PerfilUsuario es la clase base abstracta: por defecto no permite nada.
// - Cada rol es una subclase que sobrescribe (override) solo lo que ese rol sí puede hacer.
// - PerfilAdministrador hereda de PerfilDocente: puede todo lo del docente y además gestionar usuarios.
// Así los ViewModels preguntan "cuenta.perfil.puedeX" sin saber qué rol es (polimorfismo).
abstract class PerfilUsuario(val cuenta: Cuenta) {
    abstract val descripcion: String

    open val puedeGestionarSectores: Boolean = false
    open val puedeGestionarCultivos: Boolean = false
    open val puedeGestionarTareas: Boolean = false
    open val puedeRevisarEntregas: Boolean = false
    open val puedeEntregarTareas: Boolean = false
    open val puedeAtenderProblemas: Boolean = false
    open val puedeGestionarUsuarios: Boolean = false

    // Qué tareas ve esta cuenta. Por defecto todas; cada rol puede restringirlas.
    open fun tareasVisibles(tareas: List<Tarea>): List<Tarea> = tareas

    companion object {
        // Crea el perfil que corresponde al rol de la cuenta.
        fun para(cuenta: Cuenta): PerfilUsuario = when (cuenta.tipo) {
            TipoCuenta.ADMINISTRADOR -> PerfilAdministrador(cuenta)
            TipoCuenta.DOCENTE -> PerfilDocente(cuenta)
            TipoCuenta.ALUMNO -> PerfilEstudiante(cuenta)
            TipoCuenta.ENCARGADO -> PerfilEncargado(cuenta)
        }
    }
}

// Docente: administra sectores, cultivos y tareas, y revisa las entregas.
open class PerfilDocente(cuenta: Cuenta) : PerfilUsuario(cuenta) {
    override val descripcion = "Crea sectores, cultivos y tareas, y revisa las evidencias."
    override val puedeGestionarSectores = true
    override val puedeGestionarCultivos = true
    override val puedeGestionarTareas = true
    override val puedeRevisarEntregas = true
    override val puedeAtenderProblemas = true
}

// Administrador: todo lo del docente (herencia) y además gestiona las cuentas de usuario.
class PerfilAdministrador(cuenta: Cuenta) : PerfilDocente(cuenta) {
    override val descripcion = "Administra el huerto completo y las cuentas de usuario."
    override val puedeGestionarUsuarios = true
}

// Estudiante: entrega sus tareas y reporta problemas. Solo ve las tareas asignadas a él.
class PerfilEstudiante(cuenta: Cuenta) : PerfilUsuario(cuenta) {
    override val descripcion = "Entrega sus tareas con foto y comentario, y reporta problemas."
    override val puedeEntregarTareas = true
    override fun tareasVisibles(tareas: List<Tarea>) = tareas.filter { tarea -> tarea.responsableId == cuenta.codigo }
}

// Encargado de mantenimiento: atiende los problemas, cambia el estado de los sectores
// y ve las tareas de mantenimiento.
class PerfilEncargado(cuenta: Cuenta) : PerfilUsuario(cuenta) {
    override val descripcion = "Atiende los problemas reportados y el mantenimiento de los sectores."
    override val puedeGestionarSectores = true
    override val puedeAtenderProblemas = true
    override fun tareasVisibles(tareas: List<Tarea>) = tareas.filter { tarea -> tarea.tipo == TipoTarea.MANTENIMIENTO }
}
