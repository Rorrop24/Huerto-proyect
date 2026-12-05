package cl.duoc.huerto.usuarios.service;

import cl.duoc.huerto.usuarios.controller.dto.*;
import cl.duoc.huerto.usuarios.model.Rol;
import cl.duoc.huerto.usuarios.model.Usuario;
import cl.duoc.huerto.usuarios.repository.UsuarioRepository;
import cl.duoc.huerto.usuarios.seguridad.CifradorContrasenas;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {
    private static final int MINUTOS_CODIGO = 15;

    private final UsuarioRepository usuarios;
    private final CifradorContrasenas cifrador;
    private final Clock reloj;
    private final SecureRandom aleatorio = new SecureRandom();

    public UsuarioService(UsuarioRepository usuarios, CifradorContrasenas cifrador, Clock reloj) {
        this.usuarios = usuarios;
        this.cifrador = cifrador;
        this.reloj = reloj;
    }

    // Si se indica un rol (por ejemplo ALUMNO para asignar tareas) filtra por él.
    public List<Usuario> listar(Rol rol) {
        return rol == null ? usuarios.findAll() : usuarios.findByRolOrderByNombre(rol);
    }

    public Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }

    // El mismo mensaje para correo inexistente o contraseña mala: así no se revela qué correos existen.
    public Usuario ingresar(LoginRequest datos) {
        Usuario usuario = usuarios.findByCorreo(normalizar(datos.correo()))
                .orElseThrow(this::credencialesIncorrectas);
        if (!cifrador.verificar(datos.contrasena(), usuario.getHashContrasena(), usuario.getSal())) {
            throw credencialesIncorrectas();
        }
        return usuario;
    }

    public Usuario registrar(RegistroRequest datos) {
        String correo = normalizar(datos.correo());
        if (usuarios.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya tiene una cuenta.");
        }
        Usuario usuario = new Usuario(datos.nombre().trim(), correo, Rol.ALUMNO);
        guardarContrasena(usuario, datos.contrasena());
        return usuarios.save(usuario);
    }

    public Usuario actualizarPerfil(Long id, PerfilRequest datos) {
        Usuario usuario = buscar(id);
        String correo = normalizar(datos.correo());
        if (!correo.equals(usuario.getCorreo()) && usuarios.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya tiene una cuenta.");
        }
        usuario.setNombre(datos.nombre().trim());
        usuario.setCorreo(correo);
        return usuarios.save(usuario);
    }

    public Usuario cambiarContrasena(Long id, CambioContrasenaRequest datos) {
        Usuario usuario = buscar(id);
        if (!cifrador.verificar(datos.actual(), usuario.getHashContrasena(), usuario.getSal())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña actual no es correcta.");
        }
        guardarContrasena(usuario, datos.nueva());
        return usuarios.save(usuario);
    }

    // Paso 1: genera un código de 6 dígitos válido por 15 minutos.
    public RecuperacionResponse solicitarRecuperacion(RecuperacionRequest datos) {
        Usuario usuario = usuarios.findByCorreo(normalizar(datos.correo()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay una cuenta con ese correo."));
        String codigo = String.format("%06d", aleatorio.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(codigo);
        usuario.setVencimientoRecuperacion(LocalDateTime.now(reloj).plusMinutes(MINUTOS_CODIGO));
        usuarios.save(usuario);
        return new RecuperacionResponse("Te enviamos un código de 6 dígitos. Vence en " + MINUTOS_CODIGO + " minutos.", codigo);
    }

    // Paso 2: si el código coincide y no venció, cambia la contraseña y borra el código.
    public Usuario restablecer(RestablecerRequest datos) {
        Usuario usuario = usuarios.findByCorreo(normalizar(datos.correo()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay una cuenta con ese correo."));
        boolean vencido = usuario.getVencimientoRecuperacion() == null
                || usuario.getVencimientoRecuperacion().isBefore(LocalDateTime.now(reloj));
        if (usuario.getCodigoRecuperacion() == null || vencido || !usuario.getCodigoRecuperacion().equals(datos.codigo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código no es válido o ya venció.");
        }
        guardarContrasena(usuario, datos.contrasena());
        usuario.setCodigoRecuperacion(null);
        usuario.setVencimientoRecuperacion(null);
        return usuarios.save(usuario);
    }

    // No se puede dejar el sistema sin administrador.
    public Usuario cambiarRol(Long id, CambioRolRequest datos) {
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.ADMINISTRADOR && datos.rol() != Rol.ADMINISTRADOR
                && usuarios.countByRol(Rol.ADMINISTRADOR) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe quedar al menos un administrador.");
        }
        usuario.setRol(datos.rol());
        return usuarios.save(usuario);
    }

    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.ADMINISTRADOR && usuarios.countByRol(Rol.ADMINISTRADOR) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe quedar al menos un administrador.");
        }
        usuarios.deleteById(id);
    }

    private void guardarContrasena(Usuario usuario, String contrasena) {
        CifradorContrasenas.ContrasenaCifrada cifrada = cifrador.cifrar(contrasena);
        usuario.setHashContrasena(cifrada.hash());
        usuario.setSal(cifrada.sal());
    }

    private ResponseStatusException credencialesIncorrectas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
    }

    private static String normalizar(String correo) { return correo.trim().toLowerCase(Locale.ROOT); }
}
