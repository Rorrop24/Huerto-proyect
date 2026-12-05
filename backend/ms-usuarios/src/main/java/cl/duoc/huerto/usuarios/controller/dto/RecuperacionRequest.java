package cl.duoc.huerto.usuarios.controller.dto;

import jakarta.validation.constraints.NotBlank;

// Paso 1 de la recuperación: el usuario indica su correo.
public record RecuperacionRequest(@NotBlank(message = "Escribe tu correo.") String correo) { }
