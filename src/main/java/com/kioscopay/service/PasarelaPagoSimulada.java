package com.kioscopay.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

/**
 * Pasarela simulada: aprueba todo pago, salvo cuando el medio de pago contiene "RECHAZ"
 * (por ejemplo "TARJETA_RECHAZADA"), lo que permite probar el escenario de pago rechazado.
 */
@Component
public class PasarelaPagoSimulada implements PasarelaPago {

    @Override
    public ResultadoPago cobrar(BigDecimal monto, String medioPago) {
        if (medioPago != null && medioPago.toUpperCase(Locale.ROOT).contains("RECHAZ")) {
            return new ResultadoPago(false, null, "Tarjeta rechazada por el emisor (simulación)");
        }
        String codigo = "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return new ResultadoPago(true, codigo, "Pago aprobado");
    }
}
