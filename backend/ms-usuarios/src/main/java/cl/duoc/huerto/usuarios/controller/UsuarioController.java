package cl.duoc.huerto.usuarios.controller;

import cl.duoc.huerto.usuarios.controller.dto.*;
import cl.duoc.huerto.usuarios.model.Rol;
import cl.duoc.huerto.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Cuentas, roles, perfil y recuperación de contraseña")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "Listar usuarios (opcional: ?rol=ALUMNO)")
    public List<UsuarioResponse> listar(@RequestParam(required = false) Rol rol) {
        return service.listar(rol).stream().map(UsuarioResponse::desde).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un usuario por ID")
    public UsuarioResponse buscar(@PathVariable Long id) { return UsuarioResponse.desde(service.buscar(id)); }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con correo y contraseña")
    public UsuarioResponse ingresar(@Valid @RequestBody LoginRequest datos) { return UsuarioResponse.desde(service.ingresar(datos)); }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una cuenta de estudiante")
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest datos) { return UsuarioResponse.desde(service.registrar(datos)); }

    @PutMapping("/{id}/perfil")
    @Operation(summary = "Modificar nombre y correo del perfil")
    public UsuarioResponse actualizarPerfil(@PathVariable Long id, @Valid @RequestBody PerfilRequest datos) {
        return UsuarioResponse.desde(service.actualizarPerfil(id, datos));
    }

    @PutMapping("/{id}/contrasena")
    @Operation(summary = "Cambiar la contraseña (pide la actual)")
    public UsuarioResponse cambiarContrasena(@PathVariable Long id, @Valid @RequestBody CambioContrasenaRequest datos) {
        return UsuarioResponse.desde(service.cambiarContrasena(id, datos));
    }

    @PostMapping("/recuperacion")
    @Operation(summary = "Paso 1: pedir un código para recuperar la contraseña")
    public RecuperacionResponse solicitarRecuperacion(@Valid @RequestBody RecuperacionRequest datos) {
        return service.solicitarRecuperacion(datos);
    }

    @PostMapping("/recuperacion/confirmar")
    @Operation(summary = "Paso 2: cambiar la contraseña con el código recibido")
    public UsuarioResponse restablecer(@Valid @RequestBody RestablecerRequest datos) {
        return UsuarioResponse.desde(service.restablecer(datos));
    }

    @PutMapping("/{id}/rol")
    @Operation(summary = "Cambiar el rol de un usuario (administrador)")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRolRequest datos) {
        return UsuarioResponse.desde(service.cambiarRol(id, datos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un usuario (administrador)")
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
