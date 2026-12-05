package cl.duoc.huerto.usuarios.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cl.duoc.huerto.usuarios.controller.dto.*;
import cl.duoc.huerto.usuarios.model.Rol;
import cl.duoc.huerto.usuarios.model.Usuario;
import cl.duoc.huerto.usuarios.repository.UsuarioRepository;
import cl.duoc.huerto.usuarios.seguridad.CifradorContrasenas;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Pruebas unitarias de las reglas de usuarios con el repositorio simulado (Mockito).
class UsuarioServiceTest {
    private final UsuarioRepository repositorio = mock(UsuarioRepository.class);
    private final CifradorContrasenas cifrador = new CifradorContrasenas();
    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneId.of("UTC"));
    private final UsuarioService service = new UsuarioService(repositorio, cifrador, reloj);
    private Usuario mateo;

    @BeforeEach
    void preparar() {
        mateo = new Usuario("Mateo Rojas", "mateo@huerto.cl", Rol.ALUMNO);
        mateo.setId(2L);
        CifradorContrasenas.ContrasenaCifrada cifrada = cifrador.cifrar("Mateo2026");
        mateo.setHashContrasena(cifrada.hash());
        mateo.setSal(cifrada.sal());
        when(repositorio.findByCorreo("mateo@huerto.cl")).thenReturn(Optional.of(mateo));
        when(repositorio.findById(2L)).thenReturn(Optional.of(mateo));
        when(repositorio.save(any(Usuario.class))).thenAnswer(llamada -> llamada.getArgument(0));
    }

    private HttpStatus estadoDe(ResponseStatusException error) { return HttpStatus.valueOf(error.getStatusCode().value()); }

    @Test
    void ingresaSoloConLaContrasenaCorrecta() {
        assertEquals("USR-002", service.ingresar(new LoginRequest(" Mateo@Huerto.cl ", "Mateo2026")).getCodigo());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.ingresar(new LoginRequest("mateo@huerto.cl", "otra")));
        assertEquals(HttpStatus.UNAUTHORIZED, estadoDe(error));
        assertThrows(ResponseStatusException.class, () -> service.ingresar(new LoginRequest("nadie@huerto.cl", "x")));
    }

    @Test
    void registraEstudiantesSinGuardarLaContrasenaEnTextoPlano() {
        Usuario nuevo = service.registrar(new RegistroRequest(" Ana ", "ANA@huerto.cl", "Huerto123"));
        assertEquals(Rol.ALUMNO, nuevo.getRol());
        assertEquals("ana@huerto.cl", nuevo.getCorreo());
        assertNotEquals("Huerto123", nuevo.getHashContrasena());
        when(repositorio.existsByCorreo("ana@huerto.cl")).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, estadoDe(assertThrows(ResponseStatusException.class,
                () -> service.registrar(new RegistroRequest("Ana", "ana@huerto.cl", "Huerto123")))));
    }

    @Test
    void actualizaPerfilYContrasena() {
        when(repositorio.existsByCorreo("sofia@huerto.cl")).thenReturn(true);
        assertThrows(ResponseStatusException.class,
                () -> service.actualizarPerfil(2L, new PerfilRequest("Mateo", "sofia@huerto.cl")));
        assertEquals("Mateo R.", service.actualizarPerfil(2L, new PerfilRequest(" Mateo R. ", "mateo@huerto.cl")).getNombre());

        assertThrows(ResponseStatusException.class,
                () -> service.cambiarContrasena(2L, new CambioContrasenaRequest("mala", "Nueva2026")));
        Usuario cambiado = service.cambiarContrasena(2L, new CambioContrasenaRequest("Mateo2026", "Nueva2026"));
        assertTrue(cifrador.verificar("Nueva2026", cambiado.getHashContrasena(), cambiado.getSal()));
        assertThrows(ResponseStatusException.class, () -> service.buscar(99L));
    }

    @Test
    void recuperaLaContrasenaConUnCodigoVigente() {
        RecuperacionResponse respuesta = service.solicitarRecuperacion(new RecuperacionRequest("mateo@huerto.cl"));
        assertEquals(6, respuesta.codigoDemo().length());
        assertEquals(LocalDateTime.of(2026, 12, 1, 12, 15), mateo.getVencimientoRecuperacion());

        assertThrows(ResponseStatusException.class,
                () -> service.restablecer(new RestablecerRequest("mateo@huerto.cl", "000000".equals(respuesta.codigoDemo()) ? "111111" : "000000", "Nueva2026")));
        service.restablecer(new RestablecerRequest("mateo@huerto.cl", respuesta.codigoDemo(), "Nueva2026"));
        assertNull(mateo.getCodigoRecuperacion());
        assertTrue(cifrador.verificar("Nueva2026", mateo.getHashContrasena(), mateo.getSal()));

        // Sin código pedido o con el código vencido no se puede restablecer.
        assertThrows(ResponseStatusException.class,
                () -> service.restablecer(new RestablecerRequest("mateo@huerto.cl", "123456", "Otra2026")));
        mateo.setCodigoRecuperacion("123456");
        mateo.setVencimientoRecuperacion(LocalDateTime.of(2026, 12, 1, 11, 0));
        assertThrows(ResponseStatusException.class,
                () -> service.restablecer(new RestablecerRequest("mateo@huerto.cl", "123456", "Otra2026")));
        assertThrows(ResponseStatusException.class,
                () -> service.solicitarRecuperacion(new RecuperacionRequest("nadie@huerto.cl")));
    }

    @Test
    void siempreQuedaAlMenosUnAdministrador() {
        Usuario admin = new Usuario("Ana", "admin@huerto.cl", Rol.ADMINISTRADOR);
        admin.setId(5L);
        when(repositorio.findById(5L)).thenReturn(Optional.of(admin));
        when(repositorio.countByRol(Rol.ADMINISTRADOR)).thenReturn(1L);
        assertThrows(ResponseStatusException.class, () -> service.cambiarRol(5L, new CambioRolRequest(Rol.DOCENTE)));
        assertThrows(ResponseStatusException.class, () -> service.eliminar(5L));

        assertEquals(Rol.ENCARGADO, service.cambiarRol(2L, new CambioRolRequest(Rol.ENCARGADO)).getRol());
        service.eliminar(2L);
        verify(repositorio).deleteById(2L);
    }
}
