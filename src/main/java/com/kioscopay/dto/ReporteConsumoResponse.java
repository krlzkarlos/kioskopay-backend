package com.kioscopay.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteConsumoResponse(Long idAlumno, String alumno, LocalDate desde, LocalDate hasta,
                                     BigDecimal totalGastado, BigDecimal porcentajeSaludable,
                                     int cantidadCompras, int cantidadAnuladas, List<VentaResponse> compras) {
}
