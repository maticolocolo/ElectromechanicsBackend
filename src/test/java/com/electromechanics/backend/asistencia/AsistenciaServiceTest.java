package com.electromechanics.backend.asistencia;

import com.electromechanics.backend.asistencia.AsistenciaDto.MarcacionRequest;
import com.electromechanics.backend.asistencia.AsistenciaDto.MarcacionResponse;
import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.usuario.Rol;
import com.electromechanics.backend.usuario.Usuario;
import com.electromechanics.backend.usuario.UsuarioRepository;
import com.electromechanics.backend.usuario.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsistenciaServiceTest {

    @Mock
    private MarcacionRepository repository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private UsuarioRepository usuarioRepository;

    private AsistenciaService service;
    private Usuario tecnico;

    @BeforeEach
    void setUp() {
        service = new AsistenciaService(repository, usuarioService, usuarioRepository);
        tecnico = new Usuario("22222222-2", "Juan Perez", "juan@mail.cl", null, "x", Rol.TECNICO, null);
        tecnico.setId(2L);
    }

    @Test
    void primeraMarcacionDebeSerEntrada() {
        when(usuarioService.buscarTecnico(2L)).thenReturn(tecnico);
        when(repository.findFirstByTecnicoIdOrderByFechaCreacionDesc(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar(new MarcacionRequest(2L, TipoMarcacion.SALIDA, -33.4, -70.6)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ENTRADA");
    }

    @Test
    void registraEntradaConCoordenadas() {
        when(usuarioService.buscarTecnico(2L)).thenReturn(tecnico);
        when(repository.findFirstByTecnicoIdOrderByFechaCreacionDesc(2L)).thenReturn(Optional.empty());
        when(repository.save(any(Marcacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(tecnico));

        MarcacionResponse respuesta = service.registrar(new MarcacionRequest(2L, TipoMarcacion.ENTRADA, -33.4, -70.6));

        assertThat(respuesta.tipo()).isEqualTo(TipoMarcacion.ENTRADA);
        assertThat(respuesta.latitud()).isEqualTo(-33.4);
        assertThat(respuesta.tecnicoNombre()).isEqualTo("Juan Perez");
    }

    @Test
    void despuesDeEntradaNoSePuedeMarcarOtraEntrada() {
        when(usuarioService.buscarTecnico(2L)).thenReturn(tecnico);
        when(repository.findFirstByTecnicoIdOrderByFechaCreacionDesc(2L))
                .thenReturn(Optional.of(new Marcacion(2L, TipoMarcacion.ENTRADA, -33.4, -70.6)));

        assertThatThrownBy(() -> service.registrar(new MarcacionRequest(2L, TipoMarcacion.ENTRADA, -33.4, -70.6)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("SALIDA");
    }
}
