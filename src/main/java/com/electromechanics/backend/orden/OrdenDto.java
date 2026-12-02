package com.electromechanics.backend.orden;

import com.electromechanics.backend.common.Fechas;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class OrdenDto {

    private OrdenDto() {
    }

    public record OrdenRequest(
            @NotBlank(message = "El título es obligatorio")
            @Size(min = 5, max = 100, message = "El título debe tener entre 5 y 100 caracteres") String titulo,
            @NotBlank(message = "La descripción es obligatoria")
            @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres") String descripcion,
            @NotBlank(message = "La sucursal es obligatoria") String sucursal,
            @NotBlank(message = "La dirección es obligatoria") String direccion,
            @NotBlank(message = "La fecha es obligatoria")
            @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}$", message = "La fecha debe tener el formato AAAA-MM-DD HH:MM")
            String fechaProgramada,
            @NotNull(message = "La prioridad es obligatoria") Prioridad prioridad,
            @NotNull(message = "Debes asignar un técnico") Long tecnicoId,
            Long supervisorId
    ) {}

    public record CambioEstadoRequest(
            @NotNull(message = "El estado es obligatorio") EstadoOrden estado
    ) {}

    public record OrdenResponse(
            Long id,
            String titulo,
            String descripcion,
            String sucursal,
            String direccion,
            String fechaProgramada,
            Prioridad prioridad,
            EstadoOrden estado,
            Long tecnicoId,
            String tecnicoNombre
    ) {
        public static OrdenResponse desde(OrdenTrabajo o, String tecnicoNombre) {
            return new OrdenResponse(o.getId(), o.getTitulo(), o.getDescripcion(), o.getSucursal(),
                    o.getDireccion(), Fechas.formatear(o.getFechaProgramada()), o.getPrioridad(),
                    o.getEstado(), o.getTecnicoId(), tecnicoNombre);
        }
    }
}
