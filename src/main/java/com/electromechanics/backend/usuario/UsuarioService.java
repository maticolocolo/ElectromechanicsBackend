package com.electromechanics.backend.usuario;

import com.electromechanics.backend.common.CredencialesInvalidasException;
import com.electromechanics.backend.common.PasswordUtil;
import com.electromechanics.backend.common.RecursoNoEncontradoException;
import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.usuario.UsuarioDto.ActualizarPerfilRequest;
import com.electromechanics.backend.usuario.UsuarioDto.LoginRequest;
import com.electromechanics.backend.usuario.UsuarioDto.RecuperarRequest;
import com.electromechanics.backend.usuario.UsuarioDto.RegistroRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio del microservicio de usuarios y autenticacion. */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final String codigoSupervisor;

    public UsuarioService(UsuarioRepository repository,
                          @Value("${electromechanics.codigo-supervisor:SUP-2026}") String codigoSupervisor) {
        this.repository = repository;
        this.codigoSupervisor = codigoSupervisor;
    }

    public Usuario login(LoginRequest request) {
        String rut = RutUtil.normalizar(request.rut());
        Usuario usuario = repository.findByRut(rut)
                .orElseThrow(() -> new CredencialesInvalidasException("RUT o contraseña incorrectos"));
        if (!PasswordUtil.coincide(request.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException("RUT o contraseña incorrectos");
        }
        return usuario;
    }

    @Transactional
    public Usuario registrar(RegistroRequest request) {
        String rut = RutUtil.normalizar(request.rut());
        if (!RutUtil.esValido(rut)) {
            throw new IllegalArgumentException("El RUT no es válido");
        }
        if (repository.existsByRut(rut)) {
            throw new ReglaNegocioException("Ya existe un usuario con ese RUT");
        }
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }
        if (request.rol() == Rol.SUPERVISOR && !codigoSupervisor.equals(request.codigoSupervisor())) {
            throw new ReglaNegocioException("Código de supervisor incorrecto");
        }
        Usuario usuario = new Usuario(
                rut,
                request.nombre().trim(),
                request.email().trim().toLowerCase(),
                vacioANull(request.telefono()),
                PasswordUtil.hash(request.password()),
                request.rol(),
                vacioANull(request.especialidad())
        );
        return repository.save(usuario);
    }

    @Transactional
    public void recuperarPassword(RecuperarRequest request) {
        Usuario usuario = repository.findByRut(RutUtil.normalizar(request.rut()))
                .filter(u -> u.getEmail().equalsIgnoreCase(request.email().trim()))
                .orElseThrow(() -> new ReglaNegocioException("El RUT y el correo no coinciden con ningún usuario"));
        usuario.setPasswordHash(PasswordUtil.hash(request.nuevaPassword()));
        repository.save(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    public Usuario buscarTecnico(Long id) {
        Usuario usuario = buscarPorId(id);
        if (!usuario.esTecnico()) {
            throw new ReglaNegocioException("El usuario " + usuario.getNombre() + " no es técnico");
        }
        return usuario;
    }

    public List<Usuario> listar(Rol rol) {
        return rol == null ? repository.findAll() : repository.findByRolOrderByNombreAsc(rol);
    }

    @Transactional
    public Usuario actualizarPerfil(Long id, ActualizarPerfilRequest request) {
        Usuario usuario = buscarPorId(id);
        String email = request.email().trim().toLowerCase();
        if (!usuario.getEmail().equalsIgnoreCase(email) && repository.existsByEmailIgnoreCase(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setTelefono(vacioANull(request.telefono()));
        usuario.setEspecialidad(vacioANull(request.especialidad()));

        if (request.nuevaPassword() != null && !request.nuevaPassword().isBlank()) {
            if (!PasswordUtil.coincide(request.passwordActual(), usuario.getPasswordHash())) {
                throw new ReglaNegocioException("La contraseña actual no es correcta");
            }
            if (request.nuevaPassword().length() < 8) {
                throw new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres");
            }
            usuario.setPasswordHash(PasswordUtil.hash(request.nuevaPassword()));
        }
        return repository.save(usuario);
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscarPorId(id);
        repository.delete(usuario);
    }

    private static String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
