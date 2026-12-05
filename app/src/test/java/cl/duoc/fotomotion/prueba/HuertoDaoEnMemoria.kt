package cl.duoc.fotomotion.prueba

import cl.duoc.fotomotion.data.local.HuertoDao
import cl.duoc.fotomotion.domain.model.*
import cl.duoc.fotomotion.domain.seguridad.CifradorContrasenas
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// DAO falso: guarda todo en listas en memoria en vez de usar Room.
// En las pruebas, los servidores falsos (HuertoApiEnMemoria, UsuariosApiEnMemoria) también revisan estas banderas:
// - "fallar = true": cada operación lanza un error inesperado.
// - "cancelar = true": la operación se cancela (por ejemplo, si el usuario sale de la pantalla).
// - "pausa": la operación espera hasta completar la pausa, como un servidor lento.
// - "sinConexion = true": el servidor no responde (backend apagado).
class HuertoDaoEnMemoria : HuertoDao {
    val sectores = MutableStateFlow<List<Sector>>(emptyList())
    val cultivos = MutableStateFlow<List<Cultivo>>(emptyList())
    val tareas = MutableStateFlow<List<Tarea>>(emptyList())
    val problemas = MutableStateFlow<List<Problema>>(emptyList())
    val usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    var fallar = false
    var cancelar = false
    var sinConexion = false
    var pausa: CompletableDeferred<Unit>? = null
    private var siguienteId = 1

    fun nuevoId() = siguienteId++

    suspend fun simularBase() {
        pausa?.await()
        if (cancelar) throw CancellationException("Operación cancelada")
        if (fallar) throw IllegalStateException("Falla simulada de la base de datos")
    }

    // Igual que Room con REPLACE: si el ID ya existe se reemplaza; si es nuevo se agrega al inicio.
    private fun <T> MutableStateFlow<List<T>>.guardar(registro: T, idDe: (T) -> Int) {
        value = if (value.any { actual -> idDe(actual) == idDe(registro) })
            value.map { actual -> if (idDe(actual) == idDe(registro)) registro else actual }
        else listOf(registro) + value
    }

    override suspend fun agregarSector(sector: Sector) { simularBase(); sectores.guardar(if (sector.id == 0) sector.copy(id = nuevoId()) else sector) { it.id } }
    override suspend fun actualizarSector(sector: Sector) { simularBase(); sectores.guardar(sector) { it.id } }
    override suspend fun eliminarSector(sector: Sector) { simularBase(); sectores.value = sectores.value.filterNot { actual -> actual.id == sector.id } }
    override fun observarSectores(): Flow<List<Sector>> = sectores
    override suspend fun guardarSectores(sectores: List<Sector>) { sectores.forEach { sector -> this.sectores.guardar(sector) { it.id } } }
    override suspend fun borrarSectores() { sectores.value = emptyList() }

    override suspend fun agregarCultivo(cultivo: Cultivo) { simularBase(); cultivos.guardar(if (cultivo.id == 0) cultivo.copy(id = nuevoId()) else cultivo) { it.id } }
    override suspend fun actualizarCultivo(cultivo: Cultivo) { simularBase(); cultivos.guardar(cultivo) { it.id } }
    override suspend fun eliminarCultivo(cultivo: Cultivo) { simularBase(); cultivos.value = cultivos.value.filterNot { actual -> actual.id == cultivo.id } }
    override fun observarCultivos(): Flow<List<Cultivo>> = cultivos
    override suspend fun guardarCultivos(cultivos: List<Cultivo>) { cultivos.forEach { cultivo -> this.cultivos.guardar(cultivo) { it.id } } }
    override suspend fun borrarCultivos() { cultivos.value = emptyList() }

    override suspend fun agregarTarea(tarea: Tarea) { simularBase(); tareas.guardar(if (tarea.id == 0) tarea.copy(id = nuevoId()) else tarea) { it.id } }
    override suspend fun actualizarTarea(tarea: Tarea) { simularBase(); tareas.guardar(tarea) { it.id } }
    override suspend fun eliminarTarea(tarea: Tarea) { simularBase(); tareas.value = tareas.value.filterNot { actual -> actual.id == tarea.id } }
    override fun observarTareas(): Flow<List<Tarea>> = tareas
    override suspend fun guardarTareas(tareas: List<Tarea>) { tareas.forEach { tarea -> this.tareas.guardar(tarea) { it.id } } }
    override suspend fun borrarTareas() { tareas.value = emptyList() }

    override suspend fun agregarProblema(problema: Problema) { simularBase(); problemas.guardar(if (problema.id == 0) problema.copy(id = nuevoId()) else problema) { it.id } }
    override suspend fun actualizarProblema(problema: Problema) { simularBase(); problemas.guardar(problema) { it.id } }
    override fun observarProblemas(): Flow<List<Problema>> = problemas
    override suspend fun guardarProblemas(problemas: List<Problema>) { problemas.forEach { problema -> this.problemas.guardar(problema) { it.id } } }
    override suspend fun borrarProblemas() { problemas.value = emptyList() }

    // Como Room con REPLACE y el índice único del correo: un correo repetido reemplaza al usuario anterior.
    override suspend fun agregarUsuario(usuario: Usuario): Long {
        simularBase()
        val guardado = if (usuario.id == 0) usuario.copy(id = nuevoId()) else usuario
        usuarios.value = usuarios.value.filterNot { actual -> actual.id == guardado.id || actual.correo == guardado.correo } + guardado
        return guardado.id.toLong()
    }
    override suspend fun buscarUsuarioPorCorreo(correoBuscado: String): Usuario? {
        simularBase()
        return usuarios.value.find { usuario -> usuario.correo == correoBuscado }
    }
    override suspend fun buscarUsuarioPorId(idBuscado: Int): Usuario? = usuarios.value.find { usuario -> usuario.id == idBuscado }
    override fun observarUsuariosPorRol(rolBuscado: TipoCuenta): Flow<List<Usuario>> =
        usuarios.map { lista -> lista.filter { usuario -> usuario.rol == rolBuscado }.sortedBy { usuario -> usuario.nombre } }
    override fun observarUsuarios(): Flow<List<Usuario>> = usuarios.map { lista -> lista.sortedBy { usuario -> usuario.nombre } }
    override suspend fun eliminarUsuario(idBuscado: Int) { usuarios.value = usuarios.value.filterNot { usuario -> usuario.id == idBuscado } }
    override suspend fun borrarUsuariosExcepto(idsVigentes: List<Int>) { usuarios.value = usuarios.value.filter { usuario -> usuario.id in idsVigentes } }

    override suspend fun contarCultivosDeSector(codigoBuscado: Int) = cultivos.value.count { cultivo -> cultivo.sectorId == codigoBuscado }
    override suspend fun contarTareasDeSector(codigoBuscado: Int) = tareas.value.count { tarea -> tarea.sectorId == codigoBuscado }
    override suspend fun contarTareasDeCultivo(codigoBuscado: Int) = tareas.value.count { tarea -> tarea.cultivoId == codigoBuscado }

    // Agrega las cuentas de demostración con su contraseña cifrada, como hace la base real.
    fun agregarCuentasDemo() {
        usuarios.value = CuentasDemo.lista.map { cuenta ->
            val cifrada = CifradorContrasenas.cifrar(cuenta.contrasena)
            Usuario(cuenta.id, cuenta.nombre, cuenta.correo, cuenta.rol, cifrada.hash, cifrada.sal)
        }
        siguienteId = 100
    }
}
