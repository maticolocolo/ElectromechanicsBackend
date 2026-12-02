package com.electromechanics.backend.informe;

import com.electromechanics.backend.common.Fechas;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class InformeDto {

    private InformeDto() {
    }

    public record InformeRequest(
            @NotNull(message = "La orden es obligatoria") Long ordenId,
            @NotNull(message = "El técnico es obligatorio") Long tecnicoId,
            @NotBlank(message = "Describe el trabajo realizado")
            @Size(min = 15, max = 1000, message = "El trabajo realizado debe tener entre 15 y 1000 caracteres")
            String trabajoRealizado,
            @Size(max = 300, message = "Los repuestos no pueden superar 300 caracteres") String repuestos,
            @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres") String observaciones,
            @NotBlank(message = "La fotografía de evidencia es obligatoria") String fotoBase64,
            Double latitud,
            Double longitud
    ) {}

    public record RevisionRequest(
            @NotNull(message = "Indica si el informe se aprueba o rechaza") Boolean aprobado,
            @Size(max = 300, message = "El comentario no puede superar 300 caracteres") String comentario
    ) {}

    public record InformeResponse(
            Long id,
            Long ordenId,
            String ordenTitulo,
            Long tecnicoId,
            String tecnicoNombre,
            String trabajoRealizado,
            String repuestos,
            String observaciones,
            String fotoBase64,
            Double latitud,
            Double longitud,
            String fecha,
            EstadoRevision estadoRevision,
            String comentarioSupervisor
    ) {
        public static InformeResponse desde(Informe i, String ordenTitulo, String tecnicoNombre) {
            return new InformeResponse(i.getId(), i.getOrdenId(), ordenTitulo, i.getTecnicoId(), tecnicoNombre,
                    i.getTrabajoRealizado(), i.getRepuestos(), i.getObservaciones(), i.getFotoBase64(),
                    i.getLatitud(), i.getLongitud(), Fechas.formatear(i.getFechaCreacion()),
                    i.getEstadoRevision(), i.getComentarioSupervisor());
        }
    }
}
