package cl.duoc.fotomotion.domain

import cl.duoc.fotomotion.domain.error.RechazoServidor
import cl.duoc.fotomotion.domain.error.SinConexion
import cl.duoc.fotomotion.domain.error.mensajeAlSincronizar
import cl.duoc.fotomotion.domain.error.mensajePara
import cl.duoc.fotomotion.domain.model.*
import cl.duoc.fotomotion.prueba.Datos
import org.junit.Assert.*
import org.junit.Test

// Herencia y polimorfismo de los roles, errores propios y la lógica del clima.
class PerfilesYClimaTest {
    private val tareas = listOf(
        Tarea(id = 1, descripcion = "Regar", sectorId = 1, responsableId = "USR-002"),
        Tarea(id = 2, descripcion = "Cosechar", sectorId = 1, responsableId = "USR-003"),
        Tarea(id = 3, descripcion = "Arreglar llave", sectorId = 1, tipo = TipoTarea.MANTENIMIENTO)
    )

    @Test
    fun cadaRolCreaSuPerfilConPermisosDistintos() {
        val administrador = Datos.administradora.perfil
        assertTrue(administrador is PerfilAdministrador)
        assertTrue(administrador is PerfilDocente) // el administrador hereda del docente
        assertTrue(administrador.puedeGestionarUsuarios && administrador.puedeGestionarTareas && administrador.puedeRevisarEntregas)

        val docente = Datos.docente.perfil
        assertTrue(docente is PerfilDocente)
        assertTrue(docente.puedeGestionarSectores && docente.puedeGestionarCultivos && docente.puedeAtenderProblemas)
        assertFalse(docente.puedeGestionarUsuarios || docente.puedeEntregarTareas)

        val estudiante = Datos.mateo.perfil
        assertTrue(estudiante is PerfilEstudiante)
        assertTrue(estudiante.puedeEntregarTareas)
        assertFalse(estudiante.puedeGestionarSectores || estudiante.puedeGestionarCultivos || estudiante.puedeGestionarTareas
            || estudiante.puedeRevisarEntregas || estudiante.puedeAtenderProblemas || estudiante.puedeGestionarUsuarios)

        val encargado = Datos.encargado.perfil
        assertTrue(encargado is PerfilEncargado)
        assertTrue(encargado.puedeGestionarSectores && encargado.puedeAtenderProblemas)
        assertFalse(encargado.puedeGestionarTareas || encargado.puedeEntregarTareas || encargado.puedeGestionarCultivos)

        // Cada rol tiene su propia descripción (polimorfismo).
        assertEquals(4, listOf(administrador, docente, estudiante, encargado).map { perfil -> perfil.descripcion }.distinct().size)
    }

    @Test
    fun cadaRolVeSusPropiasTareas() {
        assertEquals(3, tareas.visiblesPara(Datos.administradora).size)
        assertEquals(3, tareas.visiblesPara(Datos.docente).size)
        assertEquals(listOf("Regar"), tareas.visiblesPara(Datos.mateo).map { tarea -> tarea.descripcion })
        assertEquals(listOf("Arreglar llave"), tareas.visiblesPara(Datos.encargado).map { tarea -> tarea.descripcion })
        assertTrue(tareas.visiblesPara(null).isEmpty())
    }

    @Test
    fun laCuentaConoceSuIdYElRolSeLeeDesdeTexto() {
        assertEquals(5, Datos.administradora.id)
        assertEquals(0, Cuenta("sin-codigo", "X", TipoCuenta.ALUMNO).id)
        assertEquals(TipoCuenta.ENCARGADO, TipoCuenta.desde("ENCARGADO"))
        assertEquals(TipoCuenta.ADMINISTRADOR, TipoCuenta.desde("ADMINISTRADOR"))
        assertEquals(TipoCuenta.ALUMNO, TipoCuenta.desde("OTRO"))
    }

    @Test
    fun losErroresPropiosEntreganUnMensajeParaElUsuario() {
        assertEquals("Sin conexión con el servidor. Revisa que los microservicios estén encendidos.",
            SinConexion().mensajePara("General"))
        val rechazo = RechazoServidor(409, "El sector está fuera de uso.")
        assertEquals(409, rechazo.codigoHttp)
        assertEquals("El sector está fuera de uso.", rechazo.mensajePara("General"))
        assertEquals("General", IllegalStateException("interno").mensajePara("General"))

        assertEquals("Sin conexión: se muestran los datos guardados en el teléfono.", SinConexion().mensajeAlSincronizar())
        assertEquals("El sector está fuera de uso.", rechazo.mensajeAlSincronizar())
        assertEquals("No se pudieron actualizar los datos del servidor.", IllegalStateException().mensajeAlSincronizar())
    }

    private fun clima(temperatura: Double = 20.0, humedad: Int = 60, lluvia: Double = 0.0, codigo: Int = 0) =
        Clima("Patio", temperatura, humedad, lluvia, 5.0, codigo, "2026-11-11T10:00")

    @Test
    fun describeElTiempoSegunElCodigoMeteorologico() {
        val esperado = mapOf(0 to "Despejado", 2 to "Parcialmente nublado", 3 to "Nublado", 45 to "Neblina", 53 to "Llovizna",
            63 to "Lluvia", 81 to "Lluvia", 73 to "Nieve", 86 to "Nieve", 96 to "Tormenta", -1 to "Sin datos")
        esperado.forEach { (codigo, descripcion) -> assertEquals(descripcion, clima(codigo = codigo).descripcion) }
    }

    @Test
    fun recomiendaComoRegarSegunElClima() {
        assertTrue(clima(lluvia = 1.0).estaLloviendo)
        assertTrue(clima(codigo = 61).estaLloviendo)
        assertTrue(clima(codigo = 81).estaLloviendo)
        assertTrue(clima(codigo = 95).estaLloviendo)
        assertFalse(clima(codigo = 3).estaLloviendo)
        assertEquals("Está lloviendo: hoy no hace falta regar.", clima(codigo = 63).recomendacionRiego)
        assertEquals("Hace calor: riega temprano o al atardecer.", clima(temperatura = 31.0).recomendacionRiego)
        assertEquals("El aire está seco: revisa la humedad del suelo antes de regar.", clima(humedad = 30).recomendacionRiego)
        assertEquals("Clima templado: sigue la frecuencia de riego de cada cultivo.", clima().recomendacionRiego)
    }
}
