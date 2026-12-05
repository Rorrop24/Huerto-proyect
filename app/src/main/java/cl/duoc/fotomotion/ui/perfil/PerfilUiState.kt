package cl.duoc.fotomotion.ui.perfil

// Formulario "Mi perfil": datos personales y cambio de contraseña.
data class PerfilUiState(
    val textoNombre: String = "",
    val textoCorreo: String = "",
    val errorNombre: String = "",
    val errorCorreo: String = "",
    val textoActual: String = "",
    val textoNueva: String = "",
    val textoConfirmacion: String = "",
    val errorActual: String = "",
    val errorNueva: String = "",
    val errorConfirmacion: String = "",
    val aviso: String = "",
    val guardando: Boolean = false
)
