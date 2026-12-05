package cl.duoc.fotomotion.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.fotomotion.data.repository.RepositorioCuentas
import cl.duoc.fotomotion.domain.error.mensajePara
import cl.duoc.fotomotion.domain.model.Cuenta
import cl.duoc.fotomotion.domain.validation.ValidadorAcceso
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Modificación del perfil: nombre, correo y contraseña de la cuenta con la sesión iniciada.
class PerfilViewModel(private val repositorioCuentas: RepositorioCuentas) : ViewModel() {
    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    // Al abrir la pantalla se cargan los datos actuales de la cuenta.
    fun cargar(cuenta: Cuenta) {
        _uiState.value = PerfilUiState(textoNombre = cuenta.nombre, textoCorreo = cuenta.correo)
    }
    fun escribirNombre(texto: String) { _uiState.value = _uiState.value.copy(textoNombre = texto, errorNombre = "", aviso = "") }
    fun escribirCorreo(texto: String) { _uiState.value = _uiState.value.copy(textoCorreo = texto, errorCorreo = "", aviso = "") }
    fun escribirActual(texto: String) { _uiState.value = _uiState.value.copy(textoActual = texto, errorActual = "", aviso = "") }
    fun escribirNueva(texto: String) { _uiState.value = _uiState.value.copy(textoNueva = texto, errorNueva = "", aviso = "") }
    fun escribirConfirmacion(texto: String) { _uiState.value = _uiState.value.copy(textoConfirmacion = texto, errorConfirmacion = "") }

    // Guarda nombre y correo en el microservicio y avisa la cuenta nueva (para el saludo y la barra).
    fun guardarPerfil(cuenta: Cuenta, alActualizar: (Cuenta) -> Unit) {
        val formulario = _uiState.value
        if (formulario.guardando) return
        val errores = ValidadorAcceso.validarPerfil(formulario.textoNombre, formulario.textoCorreo)
        _uiState.value = formulario.copy(errorNombre = errores.nombre, errorCorreo = errores.correo)
        if (!errores.esValido) return
        guardar("No se pudo guardar tu perfil.") {
            val actualizada = repositorioCuentas.actualizarPerfil(cuenta, formulario.textoNombre, formulario.textoCorreo)
            alActualizar(actualizada)
            _uiState.value = _uiState.value.copy(textoNombre = actualizada.nombre, textoCorreo = actualizada.correo,
                aviso = "Perfil actualizado.")
        }
    }

    // Cambia la contraseña: pide la actual y la nueva dos veces. Al terminar los campos quedan vacíos.
    fun cambiarContrasena(cuenta: Cuenta) {
        val formulario = _uiState.value
        if (formulario.guardando) return
        val errores = ValidadorAcceso.validarCambioContrasena(formulario.textoActual, formulario.textoNueva, formulario.textoConfirmacion)
        _uiState.value = formulario.copy(errorActual = errores.actual, errorNueva = errores.nueva, errorConfirmacion = errores.confirmacion)
        if (!errores.esValido) return
        guardar("No se pudo cambiar la contraseña.") {
            repositorioCuentas.cambiarContrasena(cuenta, formulario.textoActual, formulario.textoNueva)
            _uiState.value = _uiState.value.copy(textoActual = "", textoNueva = "", textoConfirmacion = "",
                aviso = "Contraseña cambiada.")
        }
    }

    private fun guardar(mensajeError: String, operacion: suspend () -> Unit) {
        _uiState.value = _uiState.value.copy(guardando = true)
        viewModelScope.launch {
            try {
                operacion()
            } catch (problema: Exception) {
                if (problema is CancellationException) throw problema
                // Si falla, lo escrito se conserva para corregirlo.
                _uiState.value = _uiState.value.copy(aviso = problema.mensajePara(mensajeError))
            } finally { _uiState.value = _uiState.value.copy(guardando = false) }
        }
    }
}
