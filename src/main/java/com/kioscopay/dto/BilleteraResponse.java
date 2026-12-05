package com.kioscopay.dto;

import com.kioscopay.entity.Billetera;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BilleteraResponse(Long idBilletera, Long idAlumno, String alumno, BigDecimal saldo,
                                BigDecimal limiteDiario, LocalDateTime fechaActualizacion) {

    public static BilleteraResponse from(Billetera b) {
        return new BilleteraResponse(b.getIdBilletera(), b.getAlumno().getIdAlumno(), b.getAlumno().getNombreCompleto(),
                b.getSaldo(), b.getLimiteDiario(), b.getFechaActualizacion());
    }
}
