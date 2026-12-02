package com.electromechanics.backend.asistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MarcacionRepository extends JpaRepository<Marcacion, Long> {

    List<Marcacion> findAllByOrderByFechaCreacionDesc();

    List<Marcacion> findByTecnicoIdOrderByFechaCreacionDesc(Long tecnicoId);

    Optional<Marcacion> findFirstByTecnicoIdOrderByFechaCreacionDesc(Long tecnicoId);
}
