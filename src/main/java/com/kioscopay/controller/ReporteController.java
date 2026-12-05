package com.kioscopay.controller;

import com.kioscopay.dto.ReporteConsumoResponse;
import com.kioscopay.dto.ReporteVentasDiaResponse;
import com.kioscopay.service.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;

/** HU12 Reportes: consumos del hijo (PADRE) y ventas del día (ADMIN). */
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    /** GET /api/reportes/consumos?idAlumno=1&desde=2026-11-01&hasta=2026-11-30 */
    @GetMapping("/consumos")
    public ReporteConsumoResponse consumos(@RequestParam Long idAlumno,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                           Principal principal) {
        return reporteService.consumos(principal.getName(), idAlumno, desde, hasta);
    }

    /** GET /api/reportes/ventas-dia?fecha=2026-12-01 (sin fecha = hoy) */
    @GetMapping("/ventas-dia")
    public ReporteVentasDiaResponse ventasDelDia(@RequestParam(required = false)
                                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return reporteService.ventasDelDia(fecha);
    }
}
