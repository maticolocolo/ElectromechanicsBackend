package com.electromechanics.backend.usuario;

import com.electromechanics.backend.common.CredencialesInvalidasException;
import com.electromechanics.backend.common.PasswordUtil;
import com.electromechanics.backend.common.RecursoNoEncontradoException;
import com.electromechanics.backend.common.ReglaNegocioException;
import com.electromechanics.backend.usuario.UsuarioDto.ActualizarPerfilRequest;
import com.electromechanics.backend.usuario.UsuarioDto.LoginRequest;
import com.electromechanics.backend.usuario.UsuarioDto.RecuperarRequest;
import com.electromechanics.backend.usuario.UsuarioDto.RegistroRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias del servicio de usuarios. El repositorio se reemplaza por un mock. */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repository, "SUP-2026");
    }

    private Usuario tecnico() {
        Usuario u = new Usuario("22222222-2", "Juan Perez", "juan@mail.cl", "987654321",
                PasswordUtil.hash("Tecnico123"), Rol.TECNICO, "Tableros");
        u.setId(2L);
        return u;
    }

    @Test
    void loginCorrectoDevuelveUsuario() {
        when(repository.findByRut("22222222-2")).thenReturn(Optional.of(tecnico()));

        Usuario resultado = service.login(new LoginRequest("22.222.222-2", "Tecnico123"));

        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
    }

    @Test
    void loginConPasswordIncorrectaLanzaExcepcion() {
        when(repository.findByRut("22222222-2")).thenReturn(Optional.of(tecnico()));

        assertThatThrownBy(() -> service.login(new LoginRequest("22222222-2", "otra")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void loginConRutInexistenteLanzaExcepcion() {
        when(repository.findByRut("12345678-5")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("12345678-5", "x")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void registroGuardaPasswordComoHash() {
        when(repository.existsByRut("12345678-5")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("nuevo@mail.cl")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario nuevo = service.registrar(new RegistroRequest("12.345.678-5", "Nuevo Tecnico",
                "nuevo@mail.cl", "912345678", "Clave1234", Rol.TECNICO, "Bombas", null));

        assertThat(nuevo.getRut()).isEqualTo("12345678-5");
        assertThat(nuevo.getPasswordHash()).isNotEqualTo("Clave1234").hasSize(64);
    }

    @Test
    void registroRechazaRutInvalido() {
        assertThatThrownBy(() -> service.registrar(new RegistroRequest("12.345.678-9", "Nombre",
                "a@mail.cl", null, "Clave1234", Rol.TECNICO, null, null)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void registroRechazaRutDuplicado() {
        when(repository.existsByRut("12345678-5")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(new RegistroRequest("12345678-5", "Nombre",
                "a@mail.cl", null, "Clave1234", Rol.TECNICO, null, null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("RUT");
    }

    @Test
    void registroDeSupervisorExigeCodigoCorrecto() {
        when(repository.existsByRut("12345678-5")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("s@mail.cl")).thenReturn(false);

        assertThatThrownBy(() -> service.registrar(new RegistroRequest("12345678-5", "Supervisor",
                "s@mail.cl", null, "Clave1234", Rol.SUPERVISOR, null, "MAL")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("supervisor");
    }

    @Test
    void recuperarPasswordCambiaElHash() {
        Usuario usuario = tecnico();
        when(repository.findByRut("22222222-2")).thenReturn(Optional.of(usuario));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        service.recuperarPassword(new RecuperarRequest("22222222-2", "JUAN@mail.cl", "NuevaClave1"));

        assertThat(PasswordUtil.coincide("NuevaClave1", usuario.getPasswordHash())).isTrue();
    }

    @Test
    void recuperarPasswordConCorreoQueNoCoincideFalla() {
        when(repository.findByRut("22222222-2")).thenReturn(Optional.of(tecnico()));

        assertThatThrownBy(() -> service.recuperarPassword(
                new RecuperarRequest("22222222-2", "otro@mail.cl", "NuevaClave1")))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void actualizarPerfilCambiaDatosYPassword() {
        Usuario usuario = tecnico();
        when(repository.findById(2L)).thenReturn(Optional.of(usuario));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario actualizado = service.actualizarPerfil(2L, new ActualizarPerfilRequest(
                "Juan P. Soto", "juan@mail.cl", "911112222", "Motores", "Tecnico123", "OtraClave99"));

        assertThat(actualizado.getNombre()).isEqualTo("Juan P. Soto");
        assertThat(actualizado.getEspecialidad()).isEqualTo("Motores");
        assertThat(PasswordUtil.coincide("OtraClave99", actualizado.getPasswordHash())).isTrue();
    }

    @Test
    void actualizarPerfilConPasswordActualIncorrectaFalla() {
        when(repository.findById(2L)).thenReturn(Optional.of(tecnico()));

        assertThatThrownBy(() -> service.actualizarPerfil(2L, new ActualizarPerfilRequest(
                "Juan", "juan@mail.cl", null, null, "mala", "OtraClave99")))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void buscarTecnicoRechazaSupervisor() {
        Usuario supervisor = new Usuario("11111111-1", "Sup", "s@mail.cl", null, "x", Rol.SUPERVISOR, null);
        supervisor.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(supervisor));

        assertThatThrownBy(() -> service.buscarTecnico(1L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void buscarUsuarioInexistenteLanza404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void listarFiltraPorRol() {
        when(repository.findByRolOrderByNombreAsc(Rol.TECNICO)).thenReturn(List.of(tecnico()));

        assertThat(service.listar(Rol.TECNICO)).hasSize(1);
    }
}
