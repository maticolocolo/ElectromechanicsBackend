package com.electromechanics.backend.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO (objetos de transferencia) del microservicio de usuarios. */
public final class UsuarioDto {

    private UsuarioDto() {
    }

    public record LoginRequest(
            @NotBlank(message = "El RUT es obligatorio") String rut,
            @NotBlank(message = "La contraseña es obligatoria") String password
    ) {}

    public record RegistroRequest(
            @NotBlank(message = "El RUT es obligatorio") String rut,
            @NotBlank(message = "El nombre es obligatorio")
            @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres") String nombre,
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido") String email,
            @Pattern(regexp = "^$|^(\\+?56)?9\\d{8}$", message = "El teléfono debe ser un celular chileno (9XXXXXXXX)") String telefono,
            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres") String password,
            @NotNull(message = "El rol es obligatorio") Rol rol,
            String especialidad,
            String codigoSupervisor
    ) {}

    public record RecuperarRequest(
            @NotBlank(message = "El RUT es obligatorio") String rut,
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido") String email,
            @NotBlank(message = "La nueva contraseña es obligatoria")
            @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres") String nuevaPassword
    ) {}

    public record ActualizarPerfilRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres") String nombre,
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido") String email,
            @Pattern(regexp = "^$|^(\\+?56)?9\\d{8}$", message = "El teléfono debe ser un celular chileno (9XXXXXXXX)") String telefono,
            String especialidad,
            String passwordActual,
            String nuevaPassword
    ) {}

    public record UsuarioResponse(
            Long id,
            String rut,
            String nombre,
            String email,
            String telefono,
            Rol rol,
            String especialidad
    ) {
        public static UsuarioResponse desde(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getRut(), u.getNombre(), u.getEmail(),
                    u.getTelefono(), u.getRol(), u.getEspecialidad());
        }
    }

    public record MensajeResponse(String mensaje) {}
}
