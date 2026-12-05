package cl.duoc.fotomotion.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.fotomotion.data.local.BaseDatosHuerto
import cl.duoc.fotomotion.data.remote.ClienteRetrofit
import cl.duoc.fotomotion.data.repository.RepositorioClima
import cl.duoc.fotomotion.data.repository.RepositorioCuentas
import cl.duoc.fotomotion.data.repository.RepositorioHuerto
import cl.duoc.fotomotion.ui.acceso.AccesoViewModel
import cl.duoc.fotomotion.ui.alertas.AlertasViewModel
import cl.duoc.fotomotion.ui.tareas.TareasViewModel
import cl.duoc.fotomotion.ui.lecturas.LecturasViewModel
import cl.duoc.fotomotion.ui.sectores.SectoresViewModel
import cl.duoc.fotomotion.ui.problemas.ProblemasViewModel
import cl.duoc.fotomotion.ui.cultivos.CultivosViewModel
import cl.duoc.fotomotion.ui.perfil.PerfilViewModel
import cl.duoc.fotomotion.ui.usuarios.UsuariosViewModel

// Único lugar donde se crean los ViewModels con los repositorios reales (Room + Retrofit).
// Así los ViewModels no dependen de Android y se pueden probar con JUnit.
object FabricaViewModels {
    val fabrica: ViewModelProvider.Factory = viewModelFactory {
        initializer { AccesoViewModel(repositorioCuentas()) }
        initializer { SectoresViewModel(repositorio()) }
        initializer { CultivosViewModel(repositorio()) }
        initializer { TareasViewModel(repositorio(), repositorioCuentas()) }
        initializer { ProblemasViewModel(repositorio()) }
        initializer { AlertasViewModel(repositorio()) }
        initializer { LecturasViewModel(RepositorioClima(ClienteRetrofit.clima)) }
        initializer { PerfilViewModel(repositorioCuentas()) }
        initializer { UsuariosViewModel(repositorioCuentas()) }
    }

    // Cada repositorio recibe la base local (DAO de Room) y su microservicio (Retrofit).
    private fun CreationExtras.repositorio() = RepositorioHuerto(dao(), ClienteRetrofit.huerto)
    private fun CreationExtras.repositorioCuentas() = RepositorioCuentas(dao(), ClienteRetrofit.usuarios)
    private fun CreationExtras.dao() =
        BaseDatosHuerto.abrirBase(checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])).huertoDao()
}
