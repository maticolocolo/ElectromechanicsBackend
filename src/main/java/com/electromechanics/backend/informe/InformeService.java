package com.electromechanics.backend.informe;

import com.electromechanics.backend.common.RecursoNoEncontradoException;
import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.informe.InformeDto.InformeRequest;
import com.electromechanics.backend.informe.InformeDto.InformeResponse;
import com.electromechanics.backend.informe.InformeDto.RevisionRequest;
import com.electromechanics.backend.orden.EstadoOrden;
import com.electromechanics.backend.orden.OrdenRepository;
import com.electromechanics.backend.orden.OrdenTrabajo;
import com.electromechanics.backend.usuario.Usuario;
import com.electromechanics.backend.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio del microservicio de informes tecnicos. */
@Service
public class InformeService {

    private final InformeRepository repository;
    private final OrdenRepository ordenRepository;
    private final UsuarioRepository usuarioRepository;

    public InformeService(InformeRepository repository, OrdenRepository ordenRepository,
                          UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.ordenRepository = ordenRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<InformeResponse> listar(Long ordenId, Long tecnicoId) {
        List<Informe> informes;
        if (ordenId != null) {
            informes = repository.findByOrdenIdOrderByFechaCreacionDesc(ordenId);
        } else if (tecnicoId != null) {
            informes = repository.findByTecnicoIdOrderByFechaCreacionDesc(tecnicoId);
        } else {
            informes = repository.findAllByOrderByFechaCreacionDesc();
        }
        return informes.stream().map(this::aResponse).toList();
    }

    public InformeResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    /**
     * Regla: solo se puede informar una orden EN_PROCESO asignada al mismo tecnico.
     * Al registrar el informe la orden pasa automaticamente a FINALIZADA.
     */
    @Transactional
    public InformeResponse crear(InformeRequest request) {
        OrdenTrabajo orden = ordenRepository.findById(request.ordenId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden", request.ordenId()));
        if (!orden.getTecnicoId().equals(request.tecnicoId())) {
            throw new ReglaNegocioException("La orden no está asignada a este técnico");
        }
        if (orden.getEstado() != EstadoOrden.EN_PROCESO) {
            throw new ReglaNegocioException("Solo se puede informar una orden EN_PROCESO");
        }
        Informe informe = new Informe(
                request.ordenId(),
                request.tecnicoId(),
                request.trabajoRealizado().trim(),
                textoOpcional(request.repuestos()),
                textoOpcional(request.observaciones()),
                request.fotoBase64(),
                request.latitud(),
                request.longitud()
        );
        Informe guardado = repository.save(informe);
        orden.cambiarEstado(EstadoOrden.FINALIZADA);
        ordenRepository.save(orden);
        return aResponse(guardado);
    }

    /**
     * El supervisor aprueba (orden CERRADA) o rechaza (orden vuelve a EN_PROCESO).
     */
    @Transactional
    public InformeResponse revisar(Long id, RevisionRequest request) {
        Informe informe = buscar(id);
        if (informe.getEstadoRevision() != EstadoRevision.PENDIENTE) {
            throw new ReglaNegocioException("El informe ya fue revisado");
        }
        boolean aprobado = Boolean.TRUE.equals(request.aprobado());
        if (!aprobado && (request.comentario() == null || request.comentario().isBlank())) {
            throw new ReglaNegocioException("Debes indicar el motivo del rechazo");
        }
        OrdenTrabajo orden = ordenRepository.findById(informe.getOrdenId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden", informe.getOrdenId()));

        informe.setEstadoRevision(aprobado ? EstadoRevision.APROBADO : EstadoRevision.RECHAZADO);
        informe.setComentarioSupervisor(textoOpcional(request.comentario()));
        orden.cambiarEstado(aprobado ? EstadoOrden.CERRADA : EstadoOrden.EN_PROCESO);

        ordenRepository.save(orden);
        return aResponse(repository.save(informe));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Informe buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Informe", id));
    }

    private InformeResponse aResponse(Informe informe) {
        String ordenTitulo = ordenRepository.findById(informe.getOrdenId())
                .map(OrdenTrabajo::getTitulo).orElse("Orden eliminada");
        String tecnicoNombre = usuarioRepository.findById(informe.getTecnicoId())
                .map(Usuario::getNombre).orElse("Técnico eliminado");
        return InformeResponse.desde(informe, ordenTitulo, tecnicoNombre);
    }

    private static String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
