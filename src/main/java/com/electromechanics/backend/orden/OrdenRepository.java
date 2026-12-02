package com.electromechanics.backend.orden;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdenRepository extends JpaRepository<OrdenTrabajo, Long> {

    List<OrdenTrabajo> findAllByOrderByFechaProgramadaAsc();

    List<OrdenTrabajo> findByTecnicoIdOrderByFechaProgramadaAsc(Long tecnicoId);

    List<OrdenTrabajo> findByEstadoOrderByFechaProgramadaAsc(EstadoOrden estado);
}
