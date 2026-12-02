package com.electromechanics.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Endpoint de salud: permite comprobar rapidamente que el backend esta arriba. */
@RestController
public class EstadoController {

    @GetMapping("/")
    public Map<String, Object> comprobarEstado() {
        return Map.of(
                "proyecto", "Electromechanics",
                "estado", "OK",
                "microservicios", List.of(
                        "/api/auth", "/api/usuarios", "/api/ordenes", "/api/informes", "/api/asistencias")
        );
    }
}
