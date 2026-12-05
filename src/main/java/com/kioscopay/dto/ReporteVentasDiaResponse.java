package com.kioscopay.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReporteVentasDiaResponse(LocalDate fecha, BigDecimal totalVendido, int numeroVentas,
                                       String productoMasVendido, int unidadesProductoMasVendido) {
}
