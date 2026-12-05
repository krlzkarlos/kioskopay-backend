package com.kioscopay.dto;

import com.kioscopay.entity.Movimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoResponse(Long idMovimiento, String tipo, BigDecimal monto, BigDecimal saldoResultante,
                                 Long idVenta, LocalDateTime fecha) {

    public static MovimientoResponse from(Movimiento m) {
        return new MovimientoResponse(m.getIdMovimiento(), m.getTipo().name(), m.getMonto(), m.getSaldoResultante(),
                m.getVenta() == null ? null : m.getVenta().getIdVenta(), m.getFecha());
    }
}
