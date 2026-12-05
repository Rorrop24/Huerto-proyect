package cl.duoc.huerto.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Microservicio de usuarios: cuentas, roles, inicio de sesión y recuperación de contraseña.
// Corre en el puerto 8081 y usa su propia base de datos (usuarios_db).
@SpringBootApplication
public class UsuariosApplication {
    public static void main(String[] args) {
        SpringApplication.run(UsuariosApplication.class, args);
    }
}
