package cl.duoc.huerto.usuarios.repository;

import cl.duoc.huerto.usuarios.model.Rol;
import cl.duoc.huerto.usuarios.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    List<Usuario> findByRolOrderByNombre(Rol rol);
    long countByRol(Rol rol);
}
