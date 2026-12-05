package cl.duoc.fotomotion.ui.acceso

import cl.duoc.fotomotion.domain.model.Cuenta

// RECUPERAR = "Olvidé mi contraseña".
enum class ModoAcceso { INGRESAR, REGISTRARSE, RECUPERAR }

data class AccesoUiState(
    val modo: ModoAcceso = ModoAcceso.INGRESAR,
    val textoNombre: String = "",
    val textoCorreo: String = "",
    val textoContrasena: String = "",
    val textoConfirmacion: String = "",
    val textoCodigo: String = "",
    // Recuperación: false = paso 1 (pedir código), true = paso 2 (escribir código y contraseña nueva).
    val codigoEnviado: Boolean = false,
    val errorNombre: String = "",
    val errorCorreo: String = "",
    val errorContrasena: String = "",
    val errorConfirmacion: String = "",
    val errorCodigo: String = "",
    val aviso: String = "",
    val procesando: Boolean = false,
    val cuentaActiva: Cuenta? = null
)
