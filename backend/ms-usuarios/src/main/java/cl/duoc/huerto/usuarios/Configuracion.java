package cl.duoc.huerto.usuarios;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Configuracion {
    // Reloj inyectable: en las pruebas se usa uno fijo para probar el vencimiento del código.
    @Bean
    public Clock reloj() { return Clock.systemDefaultZone(); }
}
