package cl.duoc.fotomotion.domain.model

// Los 4 roles del huerto. Se guardan como texto en Room y en el microservicio de usuarios.
enum class TipoCuenta(val etiqueta: String) {
    ADMINISTRADOR("Administrador"),
    DOCENTE("Docente"),
    ALUMNO("Estudiante"),
    ENCARGADO("Encargado de mantenimiento");

    companion object {
        fun desde(codigo: String) = entries.find { tipo -> tipo.name == codigo } ?: ALUMNO
    }
}

// Cuenta con la sesión iniciada. No guarda la contraseña.
data class Cuenta(val codigo: String, val nombre: String, val tipo: TipoCuenta, val correo: String = "") {
    // "USR-005" -> 5: el ID con que el microservicio de usuarios conoce a esta cuenta.
    val id: Int get() = codigo.removePrefix("USR-").toIntOrNull() ?: 0

    // Lo que puede hacer esta cuenta depende de su rol (ver PerfilUsuario).
    val perfil: PerfilUsuario get() = PerfilUsuario.para(this)
}
