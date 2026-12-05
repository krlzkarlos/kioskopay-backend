package com.kioscopay.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PasarelaPagoSimuladaTest {

    private final PasarelaPagoSimulada pasarela = new PasarelaPagoSimulada();

    @Test
    void apruebaPagoNormal() {
        PasarelaPago.ResultadoPago r = pasarela.cobrar(BigDecimal.TEN, "TARJETA");
        assertThat(r.aprobado()).isTrue();
        assertThat(r.codigoOperacion()).startsWith("SIM-");
    }

    @Test
    void rechazaPagoDeTarjetaRechazada() {
        assertThat(pasarela.cobrar(BigDecimal.TEN, "tarjeta_rechazada").aprobado()).isFalse();
    }

    @Test
    void apruebaPagoSinMedioDePago() {
        assertThat(pasarela.cobrar(BigDecimal.TEN, null).aprobado()).isTrue();
    }
}
