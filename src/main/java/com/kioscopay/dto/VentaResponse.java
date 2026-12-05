package com.kioscopay.dto;

import com.kioscopay.entity.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(Long idVenta, Long idAlumno, String codigoAlumno, String alumno, String cajero,
                            BigDecimal total, String estado, LocalDateTime fecha, List<DetalleVentaResponse> detalles) {

    public static VentaResponse from(Venta v) {
        return new VentaResponse(v.getIdVenta(), v.getAlumno().getIdAlumno(), v.getAlumno().getCodigoAlumno(),
                v.getAlumno().getNombreCompleto(), v.getCajero().getNombres() + " " + v.getCajero().getApellidos(),
                v.getTotal(), v.getEstado().name(), v.getFecha(),
                v.getDetalles().stream().map(DetalleVentaResponse::from).toList());
    }
}
