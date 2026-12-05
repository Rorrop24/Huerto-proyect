package cl.duoc.fotomotion.domain.validation

data class ErroresIngreso(val correo: String = "", val contrasena: String = "") {
    val esValido: Boolean get() = correo.isEmpty() && contrasena.isEmpty()
}

data class ErroresRegistro(val nombre: String = "", val correo: String = "", val contrasena: String = "", val confirmacion: String = "") {
    val esValido: Boolean get() = listOf(nombre, correo, contrasena, confirmacion).all { error -> error.isEmpty() }
}

data class ErroresRecuperacion(val codigo: String = "", val contrasena: String = "", val confirmacion: String = "") {
    val esValido: Boolean get() = listOf(codigo, contrasena, confirmacion).all { error -> error.isEmpty() }
}

data class ErroresPerfil(val nombre: String = "", val correo: String = "") {
    val esValido: Boolean get() = nombre.isEmpty() && correo.isEmpty()
}

data class ErroresCambioContrasena(val actual: String = "", val nueva: String = "", val confirmacion: String = "") {
    val esValido: Boolean get() = listOf(actual, nueva, confirmacion).all { error -> error.isEmpty() }
}

// Reglas del inicio de sesión, el registro, la recuperación de contraseña y el perfil.
object ValidadorAcceso {
    fun validarIngreso(correo: String, contrasena: String) = ErroresIngreso(
        correo = ValidacionesHuerto.revisarCorreo(correo),
        contrasena = if (contrasena.isEmpty()) "Escribe tu contraseña." else ""
    )

    fun validarRegistro(nombre: String, correo: String, contrasena: String, confirmacion: String) = ErroresRegistro(
        nombre = ValidacionesHuerto.revisarTexto(nombre, 3, 50, "Escribe tu nombre."),
        correo = ValidacionesHuerto.revisarCorreo(correo),
        contrasena = ValidacionesHuerto.revisarContrasenaNueva(contrasena),
        confirmacion = revisarConfirmacion(contrasena, confirmacion)
    )

    // Paso 2 de "Olvidé mi contraseña": código de 6 dígitos y contraseña nueva repetida.
    fun validarRecuperacion(codigo: String, contrasena: String, confirmacion: String) = ErroresRecuperacion(
        codigo = when {
            codigo.isBlank() -> "Escribe el código que recibiste."
            !codigo.trim().matches(Regex("\\d{6}")) -> "El código tiene 6 dígitos."
            else -> ""
        },
        contrasena = ValidacionesHuerto.revisarContrasenaNueva(contrasena),
        confirmacion = revisarConfirmacion(contrasena, confirmacion)
    )

    fun validarPerfil(nombre: String, correo: String) = ErroresPerfil(
        nombre = ValidacionesHuerto.revisarTexto(nombre, 3, 50, "Escribe tu nombre."),
        correo = ValidacionesHuerto.revisarCorreo(correo)
    )

    fun validarCambioContrasena(actual: String, nueva: String, confirmacion: String) = ErroresCambioContrasena(
        actual = if (actual.isEmpty()) "Escribe tu contraseña actual." else "",
        nueva = when {
            nueva.isNotEmpty() && nueva == actual -> "La contraseña nueva debe ser distinta a la actual."
            else -> ValidacionesHuerto.revisarContrasenaNueva(nueva)
        },
        confirmacion = revisarConfirmacion(nueva, confirmacion)
    )

    private fun revisarConfirmacion(contrasena: String, confirmacion: String) = when {
        confirmacion.isEmpty() -> "Repite la contraseña."
        confirmacion != contrasena -> "Las contraseñas no coinciden."
        else -> ""
    }
}
