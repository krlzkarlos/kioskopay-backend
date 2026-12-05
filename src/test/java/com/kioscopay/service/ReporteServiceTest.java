package com.kioscopay.service;

import com.kioscopay.TestData;
import com.kioscopay.dto.ReporteConsumoResponse;
import com.kioscopay.dto.ReporteVentasDiaResponse;
import com.kioscopay.entity.*;
import com.kioscopay.exception.SolicitudInvalidaException;
import com.kioscopay.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** CP21: HU12. */
@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    private static final String CORREO = "padre@correo.com";
    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    @Mock private VentaRepository ventaRepository;
    @Mock private AlumnoService alumnoService;

    private ReporteService reporteService;
    private Alumno alumno;
    private Usuario cajero;
    private Producto sandwich;
    private Producto galletas;

    @BeforeEach
    void setUp() {
        reporteService = new ReporteService(ventaRepository, alumnoService, TestData.CLOCK);
        alumno = TestData.alumno(1L, TestData.usuario(1L, CORREO, Rol.PADRE));
        cajero = TestData.usuario(2L, "cajero@kioscopay.pe", Rol.CAJERO);
        sandwich = TestData.producto(10L, TestData.categoria(3, "Sándwiches"), "Sándwich de pollo", "5.00", 18, 0);
        galletas = TestData.producto(11L, TestData.categoria(4, "Snacks"), "Galletas", "1.50", 40, 2);
    }

    @Test
    void consumosCalculaTotalYPorcentajeSaludable() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(ventaRepository.findByAlumnoIdAlumnoAndFechaBetweenOrderByFechaDesc(eq(1L), any(), any())).thenReturn(List.of(
                TestData.venta(1L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, sandwich, 1),
                TestData.venta(2L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, galletas, 1),
                TestData.venta(3L, alumno, cajero, TestData.ahora(), EstadoVenta.ANULADA, galletas, 2)));

        ReporteConsumoResponse r = reporteService.consumos(CORREO, 1L, HOY.minusDays(30), HOY);

        assertThat(r.totalGastado()).isEqualByComparingTo("6.50");
        assertThat(r.porcentajeSaludable()).isEqualByComparingTo("50.0");
        assertThat(r.cantidadCompras()).isEqualTo(2);
        assertThat(r.cantidadAnuladas()).isEqualTo(1);
        assertThat(r.compras()).hasSize(3);
    }

    @Test
    void consumosSinComprasDevuelveCero() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(ventaRepository.findByAlumnoIdAlumnoAndFechaBetweenOrderByFechaDesc(eq(1L), any(), any())).thenReturn(List.of());

        ReporteConsumoResponse r = reporteService.consumos(CORREO, 1L, HOY, HOY);

        assertThat(r.totalGastado()).isEqualByComparingTo("0");
        assertThat(r.porcentajeSaludable()).isEqualByComparingTo("0");
    }

    @Test
    void consumosConRangoInvalidoLanzaError() {
        assertThatThrownBy(() -> reporteService.consumos(CORREO, 1L, HOY, HOY.minusDays(1)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("Rango de fechas inválido");
        verifyNoInteractions(ventaRepository, alumnoService);
    }

    @Test
    void ventasDelDiaCalculaTotalYProductoMasVendido() {
        when(ventaRepository.findByEstadoAndFechaBetween(eq(EstadoVenta.PAGADA), any(), any())).thenReturn(List.of(
                TestData.venta(1L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, sandwich, 1),
                TestData.venta(2L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, galletas, 3)));

        ReporteVentasDiaResponse r = reporteService.ventasDelDia(HOY);

        assertThat(r.totalVendido()).isEqualByComparingTo("9.50");
        assertThat(r.numeroVentas()).isEqualTo(2);
        assertThat(r.productoMasVendido()).isEqualTo("Galletas");
        assertThat(r.unidadesProductoMasVendido()).isEqualTo(3);
    }

    @Test
    void ventasDelDiaSinFechaUsaHoyYSinVentasDevuelveVacio() {
        when(ventaRepository.findByEstadoAndFechaBetween(eq(EstadoVenta.PAGADA), any(), any())).thenReturn(List.of());

        ReporteVentasDiaResponse r = reporteService.ventasDelDia(null);

        assertThat(r.fecha()).isEqualTo(HOY);
        assertThat(r.productoMasVendido()).isNull();
        assertThat(r.unidadesProductoMasVendido()).isZero();
    }
}
