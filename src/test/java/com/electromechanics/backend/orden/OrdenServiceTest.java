package com.electromechanics.backend.orden;

import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.orden.OrdenDto.OrdenRequest;
import com.electromechanics.backend.orden.OrdenDto.OrdenResponse;
import com.electromechanics.backend.usuario.Rol;
import com.electromechanics.backend.usuario.Usuario;
import com.electromechanics.backend.usuario.UsuarioRepository;
import com.electromechanics.backend.usuario.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository repository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private UsuarioRepository usuarioRepository;

    private OrdenService service;
    private Usuario tecnico;

    @BeforeEach
    void setUp() {
        service = new OrdenService(repository, usuarioService, usuarioRepository);
        tecnico = new Usuario("22222222-2", "Juan Perez", "juan@mail.cl", null, "x", Rol.TECNICO, null);
        tecnico.setId(2L);
    }

    private OrdenTrabajo orden(EstadoOrden estado) {
        OrdenTrabajo o = new OrdenTrabajo("Mantencion tablero", "Revision completa del tablero",
                "Sucursal Norte", "Calle 123", LocalDateTime.of(2026, 12, 10, 9, 0),
                Prioridad.ALTA, 2L, 1L);
        o.setId(10L);
        o.setEstado(estado);
        return o;
    }

    private OrdenRequest request() {
        return new OrdenRequest("Mantencion tablero", "Revision completa del tablero",
                "Sucursal Norte", "Calle 123", "2026-12-10 09:00", Prioridad.ALTA, 2L, 1L);
    }

    @Test
    void crearOrdenQuedaPendienteYConNombreDelTecnico() {
        when(usuarioService.buscarTecnico(2L)).thenReturn(tecnico);
        when(repository.save(any(OrdenTrabajo.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(tecnico));

        OrdenResponse respuesta = service.crear(request());

        assertThat(respuesta.estado()).isEqualTo(EstadoOrden.PENDIENTE);
        assertThat(respuesta.tecnicoNombre()).isEqualTo("Juan Perez");
        assertThat(respuesta.fechaProgramada()).isEqualTo("2026-12-10 09:00");
    }

    @Test
    void crearOrdenConFechaInvalidaLanzaExcepcion() {
        when(usuarioService.buscarTecnico(2L)).thenReturn(tecnico);
        OrdenRequest mala = new OrdenRequest("Mantencion tablero", "Revision completa del tablero",
                "Sucursal", "Calle", "10/12/2026", Prioridad.ALTA, 2L, 1L);

        assertThatThrownBy(() -> service.crear(mala)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void iniciarOrdenPendientePasaAEnProceso() {
        OrdenTrabajo orden = orden(EstadoOrden.PENDIENTE);
        when(repository.findById(10L)).thenReturn(Optional.of(orden));
        when(repository.save(orden)).thenReturn(orden);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(tecnico));

        OrdenResponse respuesta = service.cambiarEstado(10L, EstadoOrden.EN_PROCESO);

        assertThat(respuesta.estado()).isEqualTo(EstadoOrden.EN_PROCESO);
    }

    @Test
    void transicionInvalidaLanzaReglaNegocio() {
        when(repository.findById(10L)).thenReturn(Optional.of(orden(EstadoOrden.PENDIENTE)));

        assertThatThrownBy(() -> service.cambiarEstado(10L, EstadoOrden.CERRADA))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void soloSeEliminanOrdenesPendientes() {
        OrdenTrabajo enProceso = orden(EstadoOrden.EN_PROCESO);
        when(repository.findById(10L)).thenReturn(Optional.of(enProceso));

        assertThatThrownBy(() -> service.eliminar(10L)).isInstanceOf(ReglaNegocioException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void eliminarOrdenPendiente() {
        OrdenTrabajo pendiente = orden(EstadoOrden.PENDIENTE);
        when(repository.findById(10L)).thenReturn(Optional.of(pendiente));

        service.eliminar(10L);

        verify(repository).delete(pendiente);
    }

    @Test
    void noSeEditaUnaOrdenCerrada() {
        when(repository.findById(10L)).thenReturn(Optional.of(orden(EstadoOrden.CERRADA)));

        assertThatThrownBy(() -> service.actualizar(10L, request())).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void listarPorTecnicoIncluyeNombre() {
        when(repository.findByTecnicoIdOrderByFechaProgramadaAsc(2L)).thenReturn(List.of(orden(EstadoOrden.PENDIENTE)));
        when(usuarioRepository.findAll()).thenReturn(List.of(tecnico));

        List<OrdenResponse> lista = service.listar(2L, null);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).tecnicoNombre()).isEqualTo("Juan Perez");
    }
}
