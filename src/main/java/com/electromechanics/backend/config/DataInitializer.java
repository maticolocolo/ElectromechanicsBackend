package com.electromechanics.backend.config;

import com.electromechanics.backend.common.PasswordUtil;
import com.electromechanics.backend.orden.OrdenRepository;
import com.electromechanics.backend.orden.OrdenTrabajo;
import com.electromechanics.backend.orden.Prioridad;
import com.electromechanics.backend.usuario.Rol;
import com.electromechanics.backend.usuario.Usuario;
import com.electromechanics.backend.usuario.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Carga datos de demostracion la primera vez que se inicia el backend
 * (solo si la tabla de usuarios esta vacia). No se ejecuta en las pruebas.
 */
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner cargarDatosDemo(UsuarioRepository usuarios, OrdenRepository ordenes) {
        return args -> {
            if (usuarios.count() > 0) {
                return;
            }
            Usuario supervisor = usuarios.save(new Usuario("11111111-1", "Carolina Muñoz",
                    "supervisor@electromechanics.cl", "912345678",
                    PasswordUtil.hash("Super1234"), Rol.SUPERVISOR, null));
            Usuario juan = usuarios.save(new Usuario("22222222-2", "Juan Pérez",
                    "juan.perez@electromechanics.cl", "987654321",
                    PasswordUtil.hash("Tecnico123"), Rol.TECNICO, "Tableros eléctricos"));
            Usuario ana = usuarios.save(new Usuario("33333333-3", "Ana Rojas",
                    "ana.rojas@electromechanics.cl", "955554444",
                    PasswordUtil.hash("Tecnico123"), Rol.TECNICO, "Motores y bombas"));

            LocalDateTime manana = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS).withHour(9);
            ordenes.saveAll(List.of(
                    new OrdenTrabajo("Mantención preventiva tablero",
                            "Inspección de tablero eléctrico general y reapriete de conexiones.",
                            "Planta Industrial Norte", "Av. Industrial 1450, Quilicura",
                            manana, Prioridad.ALTA, juan.getId(), supervisor.getId()),
                    new OrdenTrabajo("Revisión de motor trifásico",
                            "Medición de aislación y vibraciones del motor de la bomba principal.",
                            "Centro Logístico Central", "Camino Lo Boza 230, Pudahuel",
                            manana.plusHours(5), Prioridad.MEDIA, juan.getId(), supervisor.getId()),
                    new OrdenTrabajo("Cambio de rodamientos bomba",
                            "Reemplazo de rodamientos y alineación de bomba de agua de proceso.",
                            "Taller Sur", "Pasaje Técnico 450, Maipú",
                            manana.plusDays(1), Prioridad.BAJA, ana.getId(), supervisor.getId())
            ));
        };
    }
}
