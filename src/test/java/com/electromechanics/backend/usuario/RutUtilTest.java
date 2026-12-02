package com.electromechanics.backend.usuario;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RutUtilTest {

    @Test
    void normalizaPuntosYAgregaGuion() {
        assertThat(RutUtil.normalizar("12.345.678-5")).isEqualTo("12345678-5");
        assertThat(RutUtil.normalizar("123456785")).isEqualTo("12345678-5");
        assertThat(RutUtil.normalizar("15.555.555-k")).isEqualTo("15555555-K");
    }

    @Test
    void aceptaRutConDigitoVerificadorCorrecto() {
        assertThat(RutUtil.esValido("12.345.678-5")).isTrue();
        assertThat(RutUtil.esValido("11111111-1")).isTrue();
    }

    @Test
    void rechazaRutConDigitoVerificadorIncorrecto() {
        assertThat(RutUtil.esValido("12.345.678-9")).isFalse();
        assertThat(RutUtil.esValido("abc")).isFalse();
        assertThat(RutUtil.esValido(null)).isFalse();
    }
}
