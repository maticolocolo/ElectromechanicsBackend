package com.electromechanics.backend.informe;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InformeRepository extends JpaRepository<Informe, Long> {

    List<Informe> findAllByOrderByFechaCreacionDesc();

    List<Informe> findByOrdenIdOrderByFechaCreacionDesc(Long ordenId);

    List<Informe> findByTecnicoIdOrderByFechaCreacionDesc(Long tecnicoId);
}
