package com.electromechanics.backend.orden;

import java.util.Set;

/**
 * Ciclo de vida de una orden de trabajo:
 * PENDIENTE -> EN_PROCESO -> FINALIZADA -> CERRADA (informe aprobado)
 *                                 \-> EN_PROCESO  (informe rechazado)
 */
public enum EstadoOrden {
    PENDIENTE,
    EN_PROCESO,
    FINALIZADA,
    CERRADA;

    public Set<EstadoOrden> siguientesPermitidos() {
        return switch (this) {
            case PENDIENTE -> Set.of(EN_PROCESO);
            case EN_PROCESO -> Set.of(FINALIZADA);
            case FINALIZADA -> Set.of(CERRADA, EN_PROCESO);
            case CERRADA -> Set.of();
        };
    }

    public boolean puedeCambiarA(EstadoOrden nuevo) {
        return siguientesPermitidos().contains(nuevo);
    }
}
