package com.kioscopay.service;

import java.math.BigDecimal;

/** Pasarela de pagos externa. En el alcance del curso se usa una implementación simulada. */
public interface PasarelaPago {

    ResultadoPago cobrar(BigDecimal monto, String medioPago);

    record ResultadoPago(boolean aprobado, String codigoOperacion, String mensaje) {
    }
}
