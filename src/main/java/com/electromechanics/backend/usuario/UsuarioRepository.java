package com.electromechanics.backend.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByRut(String rut);

    boolean existsByRut(String rut);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findByRolOrderByNombreAsc(Rol rol);
}
