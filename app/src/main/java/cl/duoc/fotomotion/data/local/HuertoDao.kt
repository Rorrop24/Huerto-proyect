package cl.duoc.fotomotion.data.local

import androidx.room.*
import cl.duoc.fotomotion.domain.model.Tarea
import cl.duoc.fotomotion.domain.model.Sector
import cl.duoc.fotomotion.domain.model.Problema
import cl.duoc.fotomotion.domain.model.Cultivo
import cl.duoc.fotomotion.domain.model.TipoCuenta
import cl.duoc.fotomotion.domain.model.Usuario
import kotlinx.coroutines.flow.Flow

// Consultas a la base local (Room). La base local es la copia en el teléfono de lo que hay en los microservicios:
// la app muestra siempre estos datos, y así sigue funcionando aunque no haya conexión.
// REPLACE: si llega un registro con un ID que ya existe, se reemplaza (así se guarda lo que devuelve el servidor).
@Dao
interface HuertoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun agregarSector(sector: Sector)
    @Update suspend fun actualizarSector(sector: Sector)
    @Delete suspend fun eliminarSector(sector: Sector)
    @Query("SELECT * FROM sectores ORDER BY id DESC")
    fun observarSectores(): Flow<List<Sector>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarSectores(sectores: List<Sector>)
    @Query("DELETE FROM sectores") suspend fun borrarSectores()

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun agregarCultivo(cultivo: Cultivo)
    @Update suspend fun actualizarCultivo(cultivo: Cultivo)
    @Delete suspend fun eliminarCultivo(cultivo: Cultivo)
    @Query("SELECT * FROM cultivos ORDER BY id DESC")
    fun observarCultivos(): Flow<List<Cultivo>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarCultivos(cultivos: List<Cultivo>)
    @Query("DELETE FROM cultivos") suspend fun borrarCultivos()

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun agregarTarea(tarea: Tarea)
    @Update suspend fun actualizarTarea(tarea: Tarea)
    @Delete suspend fun eliminarTarea(tarea: Tarea)
    @Query("SELECT * FROM tareas ORDER BY id DESC")
    fun observarTareas(): Flow<List<Tarea>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarTareas(tareas: List<Tarea>)
    @Query("DELETE FROM tareas") suspend fun borrarTareas()

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun agregarProblema(problema: Problema)
    @Update suspend fun actualizarProblema(problema: Problema)
    @Query("SELECT * FROM problemas ORDER BY id DESC")
    fun observarProblemas(): Flow<List<Problema>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarProblemas(problemas: List<Problema>)
    @Query("DELETE FROM problemas") suspend fun borrarProblemas()

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun agregarUsuario(usuario: Usuario): Long
    @Query("SELECT * FROM usuarios WHERE correo = :correoBuscado LIMIT 1")
    suspend fun buscarUsuarioPorCorreo(correoBuscado: String): Usuario?
    @Query("SELECT * FROM usuarios WHERE id = :idBuscado LIMIT 1")
    suspend fun buscarUsuarioPorId(idBuscado: Int): Usuario?
    @Query("SELECT * FROM usuarios WHERE rol = :rolBuscado ORDER BY nombre")
    fun observarUsuariosPorRol(rolBuscado: TipoCuenta): Flow<List<Usuario>>
    @Query("SELECT * FROM usuarios ORDER BY nombre")
    fun observarUsuarios(): Flow<List<Usuario>>
    @Query("DELETE FROM usuarios WHERE id = :idBuscado")
    suspend fun eliminarUsuario(idBuscado: Int)
    @Query("DELETE FROM usuarios WHERE id NOT IN (:idsVigentes)")
    suspend fun borrarUsuariosExcepto(idsVigentes: List<Int>)

    @Query("SELECT COUNT(*) FROM cultivos WHERE sectorId = :codigoBuscado")
    suspend fun contarCultivosDeSector(codigoBuscado: Int): Int
    @Query("SELECT COUNT(*) FROM tareas WHERE sectorId = :codigoBuscado")
    suspend fun contarTareasDeSector(codigoBuscado: Int): Int
    @Query("SELECT COUNT(*) FROM tareas WHERE cultivoId = :codigoBuscado")
    suspend fun contarTareasDeCultivo(codigoBuscado: Int): Int
}
