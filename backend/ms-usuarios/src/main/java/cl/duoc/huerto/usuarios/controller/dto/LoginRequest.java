package cl.duoc.huerto.usuarios.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Escribe tu correo.") String correo,
        @NotBlank(message = "Escribe tu contraseña.") String contrasena) { }
