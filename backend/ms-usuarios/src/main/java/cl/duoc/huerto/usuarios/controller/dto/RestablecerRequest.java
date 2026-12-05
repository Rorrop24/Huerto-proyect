package cl.duoc.huerto.usuarios.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Paso 2 de la recuperación: código recibido + contraseña nueva.
public record RestablecerRequest(
        @NotBlank(message = "Escribe tu correo.") String correo,
        @NotBlank(message = "Escribe el código de 6 dígitos.") @Pattern(regexp = "\\d{6}", message = "El código tiene 6 dígitos.") String codigo,
        @NotBlank(message = "Escribe una contraseña nueva.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,40}$", message = "La contraseña debe tener al menos 8 caracteres, con letras y números.")
        String contrasena) { }
