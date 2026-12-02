package com.electromechanics.backend.orden;

import com.electromechanics.backend.common.GlobalExceptionHandler;
import com.electromechanics.backend.common.RecursoNoEncontradoException;
import com.electromechanics.backend.orden.OrdenDto.OrdenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba los endpoints REST con MockMvc. El servicio se reemplaza por un mock. */
@ExtendWith(MockitoExtension.class)
class OrdenControllerTest {

    @Mock
    private OrdenService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OrdenController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private OrdenResponse ejemplo() {
        return new OrdenResponse(1L, "Mantencion tablero", "Revision completa", "Norte", "Calle 1",
                "2026-12-10 09:00", Prioridad.ALTA, EstadoOrden.PENDIENTE, 2L, "Juan Perez");
    }

    @Test
    void getOrdenesDevuelveLista() throws Exception {
        when(service.listar(2L, null)).thenReturn(List.of(ejemplo()));

        mockMvc.perform(get("/api/ordenes").param("tecnicoId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Mantencion tablero"))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    @Test
    void getOrdenInexistenteDevuelve404() throws Exception {
        when(service.obtener(99L)).thenThrow(new RecursoNoEncontradoException("Orden", 99L));

        mockMvc.perform(get("/api/ordenes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Orden con id 99 no existe"));
    }

    @Test
    void postOrdenValidaDevuelve201() throws Exception {
        when(service.crear(any())).thenReturn(ejemplo());
        String json = """
                {"titulo":"Mantencion tablero","descripcion":"Revision completa del tablero",
                 "sucursal":"Norte","direccion":"Calle 1","fechaProgramada":"2026-12-10 09:00",
                 "prioridad":"ALTA","tecnicoId":2,"supervisorId":1}
                """;

        mockMvc.perform(post("/api/ordenes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void postOrdenSinTituloDevuelve400() throws Exception {
        String json = """
                {"titulo":"","descripcion":"Revision completa del tablero",
                 "sucursal":"Norte","direccion":"Calle 1","fechaProgramada":"2026-12-10 09:00",
                 "prioridad":"ALTA","tecnicoId":2}
                """;

        mockMvc.perform(post("/api/ordenes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").exists());
        verify(service, never()).crear(any());
    }
}
