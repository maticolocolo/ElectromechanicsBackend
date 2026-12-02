package com.electromechanics.backend.asistencia;

import com.electromechanics.backend.asistencia.AsistenciaDto.MarcacionRequest;
import com.electromechanics.backend.asistencia.AsistenciaDto.MarcacionResponse;
import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.usuario.Usuario;
import com.electromechanics.backend.usuario.UsuarioRepository;
import com.electromechanics.backend.usuario.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio del microservicio de asistencia (jornada con GPS). */
@Service
public class AsistenciaService {

    private final MarcacionRepository repository;
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public AsistenciaService(MarcacionRepository repository, UsuarioService usuarioService,
                             UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    public List<MarcacionResponse> listar(Long tecnicoId) {
        List<Marcacion> marcaciones = tecnicoId == null
                ? repository.findAllByOrderByFechaCreacionDesc()
                : repository.findByTecnicoIdOrderByFechaCreacionDesc(tecnicoId);
        return marcaciones.stream().map(this::aResponse).toList();
    }

    /**
     * Regla: las marcaciones se alternan. La primera debe ser ENTRADA y
     * no se puede marcar dos veces seguidas el mismo tipo.
     */
    @Transactional
    public MarcacionResponse registrar(MarcacionRequest request) {
        usuarioService.buscarTecnico(request.tecnicoId());
        TipoMarcacion esperado = repository.findFirstByTecnicoIdOrderByFechaCreacionDesc(request.tecnicoId())
                .map(ultima -> ultima.getTipo() == TipoMarcacion.ENTRADA ? TipoMarcacion.SALIDA : TipoMarcacion.ENTRADA)
                .orElse(TipoMarcacion.ENTRADA);
        if (request.tipo() != esperado) {
            throw new ReglaNegocioException("Ahora corresponde marcar " + esperado);
        }
        Marcacion marcacion = new Marcacion(request.tecnicoId(), request.tipo(),
                request.latitud(), request.longitud());
        return aResponse(repository.save(marcacion));
    }

    private MarcacionResponse aResponse(Marcacion m) {
        String nombre = usuarioRepository.findById(m.getTecnicoId())
                .map(Usuario::getNombre).orElse("Técnico eliminado");
        return MarcacionResponse.desde(m, nombre);
    }
}
