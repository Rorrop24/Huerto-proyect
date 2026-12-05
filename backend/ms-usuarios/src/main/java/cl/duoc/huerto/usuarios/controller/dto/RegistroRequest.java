package cl.duoc.huerto.usuarios.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datos para crear una cuenta nueva. Las cuentas nuevas siempre parten como estudiante.
public record RegistroRequest(
        @NotBlank(message = "Escribe tu nombre.") @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres.") String nombre,
        @NotBlank(message = "Escribe tu correo.") @Email(message = "Escribe un correo válido.") String correo,
        @NotBlank(message = "Escribe una contraseña.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,40}$", message = "La contraseña debe tener al menos 8 caracteres, con letras y números.")
        String contrasena) { }
