package cl.duoc.huerto.usuarios;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

// Levanta el microservicio con H2 en memoria: Flyway crea la tabla y carga las 6 cuentas de demostración.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:usuarios;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
@AutoConfigureMockMvc
@DirtiesContext
class UsuariosIntegracionTest {
    @Autowired MockMvc mvc;

    private String json(String... pares) {
        StringBuilder texto = new StringBuilder("{");
        for (int i = 0; i < pares.length; i += 2) {
            if (i > 0) texto.append(',');
            texto.append('"').append(pares[i]).append("\":\"").append(pares[i + 1]).append('"');
        }
        return texto.append('}').toString();
    }

    @Test
    void lasCuentasDemoIngresanConSuRol() throws Exception {
        mvc.perform(post("/api/v1/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("correo", "ADMIN@huerto.cl ", "contrasena", "Admin2026")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol", is("ADMINISTRADOR")))
                .andExpect(jsonPath("$.codigo", is("USR-005")))
                .andExpect(jsonPath("$.hashContrasena").doesNotExist());
        mvc.perform(post("/api/v1/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("correo", "docente@huerto.cl", "contrasena", "otra")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", is("Correo o contraseña incorrectos.")));
        mvc.perform(get("/api/v1/usuarios").param("rol", "ALUMNO")).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void registroPerfilYRecuperacionDeContrasena() throws Exception {
        String creado = mvc.perform(post("/api/v1/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "Ana Pérez", "correo", "ana@huerto.cl", "contrasena", "Huerto123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol", is("ALUMNO")))
                .andReturn().getResponse().getContentAsString();
        String id = creado.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(post("/api/v1/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "Otra Ana", "correo", "ana@huerto.cl", "contrasena", "Huerto123")))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "Al", "correo", "malo", "contrasena", "123")))
                .andExpect(status().isBadRequest());

        mvc.perform(put("/api/v1/usuarios/" + id + "/perfil").contentType(MediaType.APPLICATION_JSON)
                        .content(json("nombre", "Ana María Pérez", "correo", "anamaria@huerto.cl")))
                .andExpect(jsonPath("$.nombre", is("Ana María Pérez")));

        String respuesta = mvc.perform(post("/api/v1/usuarios/recuperacion").contentType(MediaType.APPLICATION_JSON)
                        .content(json("correo", "anamaria@huerto.cl")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String codigo = respuesta.replaceAll(".*\"codigoDemo\":\"(\\d{6})\".*", "$1");
        mvc.perform(post("/api/v1/usuarios/recuperacion/confirmar").contentType(MediaType.APPLICATION_JSON)
                        .content(json("correo", "anamaria@huerto.cl", "codigo", codigo, "contrasena", "Nueva2026")))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("correo", "anamaria@huerto.cl", "contrasena", "Nueva2026")))
                .andExpect(status().isOk());

        mvc.perform(put("/api/v1/usuarios/" + id + "/rol").contentType(MediaType.APPLICATION_JSON)
                        .content(json("rol", "ENCARGADO")))
                .andExpect(jsonPath("$.rol", is("ENCARGADO")));
        mvc.perform(delete("/api/v1/usuarios/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/usuarios/" + id)).andExpect(status().isNotFound());
    }
}
