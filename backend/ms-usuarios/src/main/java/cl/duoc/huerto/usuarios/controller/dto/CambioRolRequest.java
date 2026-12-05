package cl.duoc.huerto.usuarios.controller.dto;

import cl.duoc.huerto.usuarios.model.Rol;
import jakarta.validation.constraints.NotNull;

// Solo el administrador cambia roles.
public record CambioRolRequest(@NotNull(message = "Elige un rol.") Rol rol) { }
