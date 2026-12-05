package cl.duoc.huerto.usuarios.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Modificación del perfil: nombre y correo.
public record PerfilRequest(
        @NotBlank(message = "Escribe tu nombre.") @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres.") String nombre,
        @NotBlank(message = "Escribe tu correo.") @Email(message = "Escribe un correo válido.") String correo) { }
