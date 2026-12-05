package cl.duoc.fotomotion

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.fotomotion.data.local.BaseDatosHuerto
import cl.duoc.fotomotion.domain.model.*
import cl.duoc.fotomotion.domain.seguridad.CifradorContrasenas
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

// Pruebas de la base local (Room) en el emulador. No necesitan los microservicios.
@RunWith(AndroidJUnit4::class)
class PruebaPersistencia {
    @Test
    fun conservaDatosAlReabrirYReemplazaPorId() = runBlocking {
        val contextoPrueba = ApplicationProvider.getApplicationContext<Context>()
        val nombrePrueba = "prueba_huerto_${System.nanoTime()}.db"
        var basePrueba = Room.databaseBuilder(contextoPrueba, BaseDatosHuerto::class.java, nombrePrueba).build()
        try {
            var dao = basePrueba.huertoDao()
            // Lo que devuelve el servidor llega con ID: Room lo guarda con ese mismo ID.
            dao.agregarSector(Sector(id = 10, nombre = "Sector prueba", ubicacion = "Patio"))
            dao.agregarSector(Sector(id = 10, nombre = "Sector prueba", ubicacion = "Invernadero"))
            dao.agregarCultivo(Cultivo(id = 20, nombre = "Lechuga", sectorId = 10, frecuenciaRiegoDias = 2))
            dao.agregarTarea(Tarea(id = 30, descripcion = "Regar lechugas", sectorId = 10, cultivoId = 20,
                estado = EstadoTarea.VALIDADA, tipo = TipoTarea.RIEGO))
            assertEquals(1, dao.contarCultivosDeSector(10))
            assertEquals(1, dao.contarTareasDeCultivo(20))
            basePrueba.close()

            basePrueba = Room.databaseBuilder(contextoPrueba, BaseDatosHuerto::class.java, nombrePrueba).build()
            dao = basePrueba.huertoDao()
            assertEquals("Invernadero", dao.observarSectores().first().single().ubicacion)
            assertEquals(EstadoTarea.VALIDADA, dao.observarTareas().first().single().estado)
            assertEquals(TipoTarea.RIEGO, dao.observarTareas().first().single().tipo)

            // Sincronizar = borrar la copia y guardar la lista del servidor.
            dao.borrarTareas()
            dao.guardarTareas(listOf(Tarea(id = 31, descripcion = "Cosechar", sectorId = 10)))
            assertEquals(listOf("Cosechar"), dao.observarTareas().first().map { tarea -> tarea.descripcion })
        } finally {
            basePrueba.close()
            contextoPrueba.deleteDatabase(nombrePrueba)
        }
    }

    @Test
    fun guardaUsuariosConRolYSoloElHash() = runBlocking {
        val contextoPrueba = ApplicationProvider.getApplicationContext<Context>()
        val basePrueba = Room.inMemoryDatabaseBuilder(contextoPrueba, BaseDatosHuerto::class.java).build()
        try {
            val dao = basePrueba.huertoDao()
            val cifrada = CifradorContrasenas.cifrar("Huerto123")
            dao.agregarUsuario(Usuario(7, "Ana Pérez", "ana@huerto.cl", TipoCuenta.ALUMNO, cifrada.hash, cifrada.sal))
            dao.agregarUsuario(Usuario(8, "Pedro Soto", "pedro@huerto.cl", TipoCuenta.ENCARGADO, cifrada.hash, cifrada.sal))
            val guardado = dao.buscarUsuarioPorCorreo("ana@huerto.cl")
            assertNotEquals("Huerto123", guardado?.hashContrasena)
            assertTrue(CifradorContrasenas.verificar("Huerto123", guardado!!.hashContrasena, guardado.sal))
            assertEquals(1, dao.observarUsuariosPorRol(TipoCuenta.ALUMNO).first().size)
            assertEquals(TipoCuenta.ENCARGADO, dao.buscarUsuarioPorId(8)?.rol)
            dao.borrarUsuariosExcepto(listOf(7))
            assertEquals(listOf("Ana Pérez"), dao.observarUsuarios().first().map { usuario -> usuario.nombre })
        } finally {
            basePrueba.close()
        }
    }
}
