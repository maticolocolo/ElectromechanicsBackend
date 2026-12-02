package com.electromechanics.backend.informe;

import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.informe.InformeDto.InformeRequest;
import com.electromechanics.backend.informe.InformeDto.InformeResponse;
import com.electromechanics.backend.informe.InformeDto.RevisionRequest;
import com.electromechanics.backend.orden.EstadoOrden;
import com.electromechanics.backend.orden.OrdenRepository;
import com.electromechanics.backend.orden.OrdenTrabajo;
import com.electromechanics.backend.orden.Prioridad;
import com.electromechanics.backend.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InformeServiceTest {

    @Mock
    private InformeRepository repository;
    @Mock
    private OrdenRepository ordenRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    private InformeService service;
    private OrdenTrabajo orden;

    @BeforeEach
    void setUp() {
        service = new InformeService(repository, ordenRepository, usuarioRepository);
        orden = new OrdenTrabajo("Mantencion", "Revision completa", "Norte", "Calle 1",
                LocalDateTime.now(), Prioridad.MEDIA, 2L, 1L);
        orden.setId(10L);
    }

    private InformeRequest request(Long tecnicoId) {
        return new InformeRequest(10L, tecnicoId, "Se reapretaron todas las conexiones del tablero",
                "Fusible 10A", "Sin novedad", "aGVsbG8=", -33.5, -70.7);
    }

    private Informe informePendiente() {
        Informe informe = new Informe(10L, 2L, "Trabajo realizado completo", null, null, "aGVsbG8=", null, null);
        informe.setId(5L);
        return informe;
    }

    @Test
    void crearInformeFinalizaLaOrden() {
        orden.setEstado(EstadoOrden.EN_PROCESO);
        when(ordenRepository.findById(10L)).thenReturn(Optional.of(orden));
        when(repository.save(any(Informe.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.findById(anyLong())).thenReturn(Optional.empty());

        InformeResponse respuesta = service.crear(request(2L));

        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.FINALIZADA);
        assertThat(respuesta.estadoRevision()).isEqualTo(EstadoRevision.PENDIENTE);
        assertThat(respuesta.repuestos()).isEqualTo("Fusible 10A");
    }

    @Test
    void noSePuedeInformarOrdenPendiente() {
        orden.setEstado(EstadoOrden.PENDIENTE);
        when(ordenRepository.findById(10L)).thenReturn(Optional.of(orden));

        assertThatThrownBy(() -> service.crear(request(2L)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("EN_PROCESO");
    }

    @Test
    void otroTecnicoNoPuedeInformarLaOrden() {
        orden.setEstado(EstadoOrden.EN_PROCESO);
        when(ordenRepository.findById(10L)).thenReturn(Optional.of(orden));

        assertThatThrownBy(() -> service.crear(request(99L)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void aprobarInformeCierraLaOrden() {
        orden.setEstado(EstadoOrden.FINALIZADA);
        Informe informe = informePendiente();
        when(repository.findById(5L)).thenReturn(Optional.of(informe));
        when(ordenRepository.findById(10L)).thenReturn(Optional.of(orden));
        when(repository.save(informe)).thenReturn(informe);
        when(usuarioRepository.findById(anyLong())).thenReturn(Optional.empty());

        InformeResponse respuesta = service.revisar(5L, new RevisionRequest(true, "Buen trabajo"));

        assertThat(respuesta.estadoRevision()).isEqualTo(EstadoRevision.APROBADO);
        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.CERRADA);
    }

    @Test
    void rechazarInformeDevuelveLaOrdenAEnProceso() {
        orden.setEstado(EstadoOrden.FINALIZADA);
        Informe informe = informePendiente();
        when(repository.findById(5L)).thenReturn(Optional.of(informe));
        when(ordenRepository.findById(10L)).thenReturn(Optional.of(orden));
        when(repository.save(informe)).thenReturn(informe);
        when(usuarioRepository.findById(anyLong())).thenReturn(Optional.empty());

        service.revisar(5L, new RevisionRequest(false, "Falta foto del tablero cerrado"));

        assertThat(informe.getEstadoRevision()).isEqualTo(EstadoRevision.RECHAZADO);
        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.EN_PROCESO);
    }

    @Test
    void rechazoSinComentarioNoSePermite() {
        when(repository.findById(5L)).thenReturn(Optional.of(informePendiente()));

        assertThatThrownBy(() -> service.revisar(5L, new RevisionRequest(false, " ")))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noSeRevisaDosVeces() {
        Informe informe = informePendiente();
        informe.setEstadoRevision(EstadoRevision.APROBADO);
        when(repository.findById(5L)).thenReturn(Optional.of(informe));

        assertThatThrownBy(() -> service.revisar(5L, new RevisionRequest(true, null)))
                .isInstanceOf(ReglaNegocioException.class);
    }
}
