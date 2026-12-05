package cl.duoc.huerto.usuarios.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambioContrasenaRequest(
        @NotBlank(message = "Escribe tu contraseña actual.") String actual,
        @NotBlank(message = "Escribe una contraseña nueva.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,40}$", message = "La contraseña debe tener al menos 8 caracteres, con letras y números.")
        String nueva) { }
