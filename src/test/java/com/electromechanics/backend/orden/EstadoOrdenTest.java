package com.electromechanics.backend.orden;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EstadoOrdenTest {

    @Test
    void transicionesPermitidas() {
        assertThat(EstadoOrden.PENDIENTE.puedeCambiarA(EstadoOrden.EN_PROCESO)).isTrue();
        assertThat(EstadoOrden.EN_PROCESO.puedeCambiarA(EstadoOrden.FINALIZADA)).isTrue();
        assertThat(EstadoOrden.FINALIZADA.puedeCambiarA(EstadoOrden.CERRADA)).isTrue();
        assertThat(EstadoOrden.FINALIZADA.puedeCambiarA(EstadoOrden.EN_PROCESO)).isTrue();
    }

    @Test
    void transicionesNoPermitidas() {
        assertThat(EstadoOrden.PENDIENTE.puedeCambiarA(EstadoOrden.FINALIZADA)).isFalse();
        assertThat(EstadoOrden.CERRADA.siguientesPermitidos()).isEmpty();
    }

    @Test
    void ordenLanzaExcepcionAnteTransicionInvalida() {
        OrdenTrabajo orden = new OrdenTrabajo();
        orden.setEstado(EstadoOrden.PENDIENTE);
        assertThatThrownBy(() -> orden.cambiarEstado(EstadoOrden.CERRADA))
                .isInstanceOf(IllegalStateException.class);
    }
}
