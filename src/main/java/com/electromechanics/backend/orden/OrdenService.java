package com.electromechanics.backend.orden;

import com.electromechanics.backend.common.Fechas;
import com.electromechanics.backend.common.RecursoNoEncontradoException;
import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.orden.OrdenDto.OrdenRequest;
import com.electromechanics.backend.orden.OrdenDto.OrdenResponse;
import com.electromechanics.backend.usuario.Usuario;
import com.electromechanics.backend.usuario.UsuarioRepository;
import com.electromechanics.backend.usuario.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Logica de negocio del microservicio de ordenes de trabajo. */
@Service
public class OrdenService {

    private final OrdenRepository repository;
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public OrdenService(OrdenRepository repository, UsuarioService usuarioService,
                        UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    public List<OrdenResponse> listar(Long tecnicoId, EstadoOrden estado) {
        List<OrdenTrabajo> ordenes;
        if (tecnicoId != null) {
            ordenes = repository.findByTecnicoIdOrderByFechaProgramadaAsc(tecnicoId);
        } else if (estado != null) {
            ordenes = repository.findByEstadoOrderByFechaProgramadaAsc(estado);
        } else {
            ordenes = repository.findAllByOrderByFechaProgramadaAsc();
        }
        if (tecnicoId != null && estado != null) {
            ordenes = ordenes.stream().filter(o -> o.getEstado() == estado).toList();
        }
        Map<Long, String> nombres = usuarioRepository.findAll().stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNombre, (a, b) -> a));
        Function<OrdenTrabajo, OrdenResponse> mapper =
                o -> OrdenResponse.desde(o, nombres.getOrDefault(o.getTecnicoId(), "Sin asignar"));
        return ordenes.stream().map(mapper).toList();
    }

    public OrdenTrabajo buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden", id));
    }

    public OrdenResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    @Transactional
    public OrdenResponse crear(OrdenRequest request) {
        usuarioService.buscarTecnico(request.tecnicoId());
        OrdenTrabajo orden = new OrdenTrabajo(
                request.titulo().trim(),
                request.descripcion().trim(),
                request.sucursal().trim(),
                request.direccion().trim(),
                Fechas.parsear(request.fechaProgramada()),
                request.prioridad(),
                request.tecnicoId(),
                request.supervisorId()
        );
        return aResponse(repository.save(orden));
    }

    @Transactional
    public OrdenResponse actualizar(Long id, OrdenRequest request) {
        OrdenTrabajo orden = buscar(id);
        if (orden.getEstado() == EstadoOrden.CERRADA) {
            throw new ReglaNegocioException("No se puede editar una orden cerrada");
        }
        usuarioService.buscarTecnico(request.tecnicoId());
        orden.setTitulo(request.titulo().trim());
        orden.setDescripcion(request.descripcion().trim());
        orden.setSucursal(request.sucursal().trim());
        orden.setDireccion(request.direccion().trim());
        orden.setFechaProgramada(Fechas.parsear(request.fechaProgramada()));
        orden.setPrioridad(request.prioridad());
        orden.setTecnicoId(request.tecnicoId());
        return aResponse(repository.save(orden));
    }

    @Transactional
    public OrdenResponse cambiarEstado(Long id, EstadoOrden nuevo) {
        OrdenTrabajo orden = buscar(id);
        try {
            orden.cambiarEstado(nuevo);
        } catch (IllegalStateException e) {
            throw new ReglaNegocioException(e.getMessage());
        }
        return aResponse(repository.save(orden));
    }

    @Transactional
    public void eliminar(Long id) {
        OrdenTrabajo orden = buscar(id);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ReglaNegocioException("Solo se pueden eliminar órdenes en estado PENDIENTE");
        }
        repository.delete(orden);
    }

    private OrdenResponse aResponse(OrdenTrabajo orden) {
        String nombre = usuarioRepository.findById(orden.getTecnicoId())
                .map(Usuario::getNombre)
                .orElse("Sin asignar");
        return OrdenResponse.desde(orden, nombre);
    }
}
