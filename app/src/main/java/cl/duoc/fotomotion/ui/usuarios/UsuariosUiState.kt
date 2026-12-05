package cl.duoc.fotomotion.ui.usuarios

import cl.duoc.fotomotion.domain.model.Cuenta

// Pantalla de administración de usuarios (solo administrador).
data class UsuariosUiState(
    val usuarios: List<Cuenta> = emptyList(),
    val aviso: String = "",
    val guardando: Boolean = false
)
