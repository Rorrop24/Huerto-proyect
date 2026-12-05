package cl.duoc.huerto.usuarios.controller.dto;

import cl.duoc.huerto.usuarios.model.Rol;
import cl.duoc.huerto.usuarios.model.Usuario;

// Lo que se devuelve de un usuario: nunca incluye el hash ni la sal.
public record UsuarioResponse(Long id, String codigo, String nombre, String correo, Rol rol) {
    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getCodigo(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
    }
}
