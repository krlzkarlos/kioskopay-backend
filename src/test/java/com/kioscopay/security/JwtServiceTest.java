package com.kioscopay.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRETO = "ZHIn/LmLDNBL+xVlRtfQHFlXJLkl4qFAt4wn64KMiBPqFoRyQSe9K87w5s0nuwPU";

    private final JwtService jwtService = new JwtService(SECRETO, 60_000);

    @Test
    void generaTokenValidoConCorreoYRol() {
        String token = jwtService.generarToken("padre@correo.com", "PADRE");

        assertThat(jwtService.esValido(token)).isTrue();
        assertThat(jwtService.extraerCorreo(token)).isEqualTo("padre@correo.com");
        assertThat(jwtService.extraerRol(token)).isEqualTo("PADRE");
    }

    @Test
    void tokenAlteradoNoEsValido() {
        String token = jwtService.generarToken("padre@correo.com", "PADRE");
        // Se cambia el primer carácter de la firma: siempre altera los bytes decodificados
        int inicioFirma = token.lastIndexOf('.') + 1;
        char reemplazo = token.charAt(inicioFirma) == 'A' ? 'B' : 'A';
        String alterado = token.substring(0, inicioFirma) + reemplazo + token.substring(inicioFirma + 1);

        assertThat(jwtService.esValido(alterado)).isFalse();
        assertThat(jwtService.esValido("no-es-un-token")).isFalse();
    }

    @Test
    void tokenVencidoNoEsValido() {
        JwtService vencido = new JwtService(SECRETO, -1_000);

        assertThat(vencido.esValido(vencido.generarToken("padre@correo.com", "PADRE"))).isFalse();
    }
}
