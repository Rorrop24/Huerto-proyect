package cl.duoc.fotomotion.ui.usuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.fotomotion.data.repository.RepositorioCuentas
import cl.duoc.fotomotion.domain.error.mensajeAlSincronizar
import cl.duoc.fotomotion.domain.error.mensajePara
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.domain.model.TipoCuenta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// El administrador ve todas las cuentas, cambia su rol o las elimina.
class UsuariosViewModel(private val repositorioCuentas: RepositorioCuentas) : ViewModel() {
    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState: StateFlow<UsuariosUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repositorioCuentas.leerUsuarios().collect { recibidos -> _uiState.value = _uiState.value.copy(usuarios = recibidos) }
        }
    }

    fun actualizar() {
        viewModelScope.launch {
            try {
                repositorioCuentas.sincronizarUsuarios()
            } catch (problema: Exception) {
                if (problema is CancellationException) throw problema
                informar(problema.mensajeAlSincronizar())
            }
        }
    }

    fun cambiarRol(administrador: Cuenta, usuario: Cuenta, rolNuevo: TipoCuenta) {
        if (!administrador.perfil.puedeGestionarUsuarios || usuario.tipo == rolNuevo) return
        // Regla de negocio: el administrador no puede quitarse su propio rol.
        if (usuario.codigo == administrador.codigo) {
            informar("No puedes cambiar tu propio rol.")
            return
        }
        ejecutar("Rol de ${usuario.nombre} cambiado a ${rolNuevo.etiqueta}.", "No se pudo cambiar el rol.") {
            repositorioCuentas.cambiarRol(usuario, rolNuevo)
        }
    }

    fun eliminarUsuario(administrador: Cuenta, usuario: Cuenta) {
        if (!administrador.perfil.puedeGestionarUsuarios) return
        if (usuario.codigo == administrador.codigo) {
            informar("No puedes eliminar tu propia cuenta.")
            return
        }
        ejecutar("Cuenta de ${usuario.nombre} eliminada.", "No se pudo eliminar la cuenta.") {
            repositorioCuentas.eliminarUsuario(usuario)
        }
    }

    private fun ejecutar(mensajeExito: String, mensajeError: String, operacion: suspend () -> Unit) {
        if (_uiState.value.guardando) return
        _uiState.value = _uiState.value.copy(guardando = true)
        viewModelScope.launch {
            try {
                operacion()
                informar(mensajeExito)
            } catch (problema: Exception) {
                if (problema is CancellationException) throw problema
                informar(problema.mensajePara(mensajeError))
            } finally { _uiState.value = _uiState.value.copy(guardando = false) }
        }
    }

    private fun informar(mensajeNuevo: String) {
        _uiState.value = _uiState.value.copy(aviso = mensajeNuevo)
    }
}
