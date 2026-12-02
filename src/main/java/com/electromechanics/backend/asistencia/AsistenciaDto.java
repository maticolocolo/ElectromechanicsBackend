package com.electromechanics.backend.asistencia;

import com.electromechanics.backend.common.Fechas;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public final class AsistenciaDto {

    private AsistenciaDto() {
    }

    public record MarcacionRequest(
            @NotNull(message = "El técnico es obligatorio") Long tecnicoId,
            @NotNull(message = "El tipo de marcación es obligatorio") TipoMarcacion tipo,
            @NotNull(message = "La latitud es obligatoria")
            @DecimalMin(value = "-90.0", message = "Latitud invalida")
            @DecimalMax(value = "90.0", message = "Latitud invalida") Double latitud,
            @NotNull(message = "La longitud es obligatoria")
            @DecimalMin(value = "-180.0", message = "Longitud invalida")
            @DecimalMax(value = "180.0", message = "Longitud invalida") Double longitud
    ) {}

    public record MarcacionResponse(
            Long id,
            Long tecnicoId,
            String tecnicoNombre,
            TipoMarcacion tipo,
            String fechaHora,
            Double latitud,
            Double longitud
    ) {
        public static MarcacionResponse desde(Marcacion m, String tecnicoNombre) {
            return new MarcacionResponse(m.getId(), m.getTecnicoId(), tecnicoNombre, m.getTipo(),
                    Fechas.formatear(m.getFechaCreacion()), m.getLatitud(), m.getLongitud());
        }
    }
}
