package com.kioscopay.service;

import com.kioscopay.dto.ReporteConsumoResponse;
import com.kioscopay.dto.ReporteVentasDiaResponse;
import com.kioscopay.dto.VentaResponse;
import com.kioscopay.entity.Alumno;
import com.kioscopay.entity.DetalleVenta;
import com.kioscopay.entity.EstadoVenta;
import com.kioscopay.entity.Venta;
import com.kioscopay.exception.SolicitudInvalidaException;
import com.kioscopay.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** HU12 Reportes de consumo (padre) y de ventas del día (administrador). */
@Service
@Transactional(readOnly = true)
public class ReporteService {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final VentaRepository ventaRepository;
    private final AlumnoService alumnoService;
    private final Clock clock;

    public ReporteService(VentaRepository ventaRepository, AlumnoService alumnoService, Clock clock) {
        this.ventaRepository = ventaRepository;
        this.alumnoService = alumnoService;
        this.clock = clock;
    }

    public ReporteConsumoResponse consumos(String correoPadre, Long idAlumno, LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new SolicitudInvalidaException("Rango de fechas inválido");
        }
        Alumno alumno = alumnoService.buscarHijo(correoPadre, idAlumno);
        List<Venta> ventas = ventaRepository.findByAlumnoIdAlumnoAndFechaBetweenOrderByFechaDesc(
                idAlumno, desde.atStartOfDay(), finDelDia(hasta));

        List<Venta> pagadas = ventas.stream().filter(v -> v.getEstado() == EstadoVenta.PAGADA).toList();
        BigDecimal totalGastado = pagadas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        int unidades = 0;
        int unidadesSaludables = 0;
        for (Venta venta : pagadas) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                unidades += detalle.getCantidad();
                if (detalle.getProducto().isEsSaludable()) {
                    unidadesSaludables += detalle.getCantidad();
                }
            }
        }
        BigDecimal porcentaje = unidades == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(unidadesSaludables).multiply(CIEN).divide(BigDecimal.valueOf(unidades), 1, RoundingMode.HALF_UP);

        return new ReporteConsumoResponse(idAlumno, alumno.getNombreCompleto(), desde, hasta, totalGastado, porcentaje,
                pagadas.size(), ventas.size() - pagadas.size(), ventas.stream().map(VentaResponse::from).toList());
    }

    public ReporteVentasDiaResponse ventasDelDia(LocalDate fecha) {
        LocalDate dia = fecha == null ? LocalDate.now(clock) : fecha;
        List<Venta> ventas = ventaRepository.findByEstadoAndFechaBetween(EstadoVenta.PAGADA, dia.atStartOfDay(), finDelDia(dia));
        BigDecimal total = ventas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Integer> unidadesPorProducto = new HashMap<>();
        for (Venta venta : ventas) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                unidadesPorProducto.merge(detalle.getProducto().getNombre(), detalle.getCantidad(), Integer::sum);
            }
        }
        Map.Entry<String, Integer> masVendido = unidadesPorProducto.entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null);

        return new ReporteVentasDiaResponse(dia, total, ventas.size(),
                masVendido == null ? null : masVendido.getKey(),
                masVendido == null ? 0 : masVendido.getValue());
    }

    private static LocalDateTime finDelDia(LocalDate dia) {
        return dia.plusDays(1).atStartOfDay().minusNanos(1_000); // 23:59:59.999999 (precisión de PostgreSQL)
    }
}
