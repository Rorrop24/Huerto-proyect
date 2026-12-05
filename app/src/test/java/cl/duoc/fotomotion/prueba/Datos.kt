package cl.duoc.fotomotion.prueba

import cl.duoc.fotomotion.data.repository.RepositorioCuentas
import cl.duoc.fotomotion.data.repository.RepositorioHuerto
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.domain.model.TipoCuenta
import kotlinx.coroutines.Dispatchers

// Cuentas y repositorios que comparten las pruebas.
object Datos {
    val docente = Cuenta("USR-001", "Profesor Carlos Silva", TipoCuenta.DOCENTE, "docente@huerto.cl")
    val mateo = Cuenta("USR-002", "Estudiante Mateo Rojas", TipoCuenta.ALUMNO, "mateo@huerto.cl")
    val sofia = Cuenta("USR-003", "Estudiante Sofía Muñoz", TipoCuenta.ALUMNO, "sofia@huerto.cl")
    val administradora = Cuenta("USR-005", "Administradora Ana Torres", TipoCuenta.ADMINISTRADOR, "admin@huerto.cl")
    val encargado = Cuenta("USR-006", "Encargado Pedro Soto", TipoCuenta.ENCARGADO, "mantencion@huerto.cl")

    // Repositorio con la base local en memoria y el microservicio falso.
    fun repositorio(dao: HuertoDaoEnMemoria) = RepositorioHuerto(dao, HuertoApiEnMemoria(dao))

    // El cifrado corre en el mismo hilo para que las pruebas no tengan que esperar.
    fun repositorioCuentas(dao: HuertoDaoEnMemoria, api: UsuariosApiEnMemoria = UsuariosApiEnMemoria(dao)) =
        RepositorioCuentas(dao, api, Dispatchers.Unconfined)
}
