package com.kioscopay.service;

import com.kioscopay.TestData;
import com.kioscopay.dto.ItemVentaRequest;
import com.kioscopay.dto.VentaRequest;
import com.kioscopay.dto.VentaResponse;
import com.kioscopay.entity.*;
import com.kioscopay.exception.*;
import com.kioscopay.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** CP14 a CP20: HU10 Registrar venta y HU11 Anular venta; además, listado de ventas. */
@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    private static final String CAJERO = "cajero@kioscopay.pe";
    private static final String CODIGO = "AL-2026-0001";

    @Mock private VentaRepository ventaRepository;
    @Mock private AlumnoRepository alumnoRepository;
    @Mock private BilleteraRepository billeteraRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private RestriccionRepository restriccionRepository;
    @Mock private MovimientoRepository movimientoRepository;
    @Mock private UsuarioRepository usuarioRepository;

    private VentaService ventaService;
    private Usuario cajero;
    private Alumno alumno;
    private Billetera billetera;
    private Producto sandwich;

    @BeforeEach
    void setUp() {
        ventaService = new VentaService(ventaRepository, alumnoRepository, billeteraRepository, productoRepository,
                restriccionRepository, movimientoRepository, usuarioRepository, TestData.CLOCK);
        cajero = TestData.usuario(2L, CAJERO, Rol.CAJERO);
        alumno = TestData.alumno(1L, TestData.usuario(1L, "padre@correo.com", Rol.PADRE));
        billetera = TestData.billetera(5L, alumno, "20.00", "8.00");
        sandwich = TestData.producto(10L, TestData.categoria(3, "Sándwiches"), "Sándwich de pollo", "5.00", 18, 0);
    }

    private static VentaRequest venta(long idProducto, int cantidad) {
        return new VentaRequest(CODIGO, List.of(new ItemVentaRequest(idProducto, cantidad)));
    }

    /** Stubs comunes hasta obtener la billetera del alumno. */
    private void alumnoValido() {
        when(usuarioRepository.findByCorreo(CAJERO)).thenReturn(Optional.of(cajero));
        when(alumnoRepository.findByCodigoAlumno(CODIGO)).thenReturn(Optional.of(alumno));
        when(billeteraRepository.findByAlumnoIdAlumno(1L)).thenReturn(Optional.of(billetera));
    }

    private void productoSinRestriccion(Producto producto) {
        when(productoRepository.findById(producto.getIdProducto())).thenReturn(Optional.of(producto));
        when(restriccionRepository.existsByAlumnoIdAlumnoAndProductoIdProducto(1L, producto.getIdProducto())).thenReturn(false);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndCategoriaIdCategoria(1L, producto.getCategoria().getIdCategoria()))
                .thenReturn(false);
    }

    private void consumoDelDia(String monto) {
        when(ventaRepository.totalPorAlumnoYRango(eq(1L), eq(EstadoVenta.PAGADA), any(), any()))
                .thenReturn(monto == null ? null : new BigDecimal(monto));
    }

    private void guardarVenta() {
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> {
            Venta v = inv.getArgument(0);
            v.setIdVenta(100L);
            return v;
        });
    }

    @Test
    void ventaValidaDescuentaSaldoYStockYRegistraConsumo() {
        alumnoValido();
        productoSinRestriccion(sandwich);
        consumoDelDia("0");
        guardarVenta();

        VentaResponse respuesta = ventaService.registrar(CAJERO, venta(10L, 1));

        assertThat(respuesta.idVenta()).isEqualTo(100L);
        assertThat(respuesta.total()).isEqualByComparingTo("5.00");
        assertThat(respuesta.estado()).isEqualTo("PAGADA");
        assertThat(billetera.getSaldo()).isEqualByComparingTo("15.00");
        assertThat(sandwich.getStock()).isEqualTo(17);
        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepository).save(captor.capture());
        assertThat(captor.getValue().getTipo()).isEqualTo(TipoMovimiento.CONSUMO);
    }

    @Test
    void ventaConProductoRepetidoSumaCantidadesYConsumoNuloSeTrataComoCero() {
        billetera.setLimiteDiario(new BigDecimal("20.00"));
        alumnoValido();
        productoSinRestriccion(sandwich);
        consumoDelDia(null);
        guardarVenta();

        VentaRequest request = new VentaRequest(CODIGO, List.of(new ItemVentaRequest(10L, 1), new ItemVentaRequest(10L, 1)));
        VentaResponse respuesta = ventaService.registrar(CAJERO, request);

        assertThat(respuesta.detalles()).hasSize(1);
        assertThat(respuesta.detalles().get(0).cantidad()).isEqualTo(2);
        assertThat(respuesta.total()).isEqualByComparingTo("10.00");
    }

    @Test
    void ventaConCajeroInexistenteLanzaNoEncontrado() {
        when(usuarioRepository.findByCorreo(CAJERO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1))).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void ventaConCodigoDeAlumnoInexistenteLanzaNoEncontrado() {
        when(usuarioRepository.findByCorreo(CAJERO)).thenReturn(Optional.of(cajero));
        when(alumnoRepository.findByCodigoAlumno(CODIGO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1))).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void ventaAAlumnoInactivoLanzaOperacionNoPermitida() {
        alumno.setActivo(false);
        when(usuarioRepository.findByCorreo(CAJERO)).thenReturn(Optional.of(cajero));
        when(alumnoRepository.findByCodigoAlumno(CODIGO)).thenReturn(Optional.of(alumno));

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1))).isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void ventaAAlumnoSinBilleteraLanzaNoEncontrado() {
        when(usuarioRepository.findByCorreo(CAJERO)).thenReturn(Optional.of(cajero));
        when(alumnoRepository.findByCodigoAlumno(CODIGO)).thenReturn(Optional.of(alumno));
        when(billeteraRepository.findByAlumnoIdAlumno(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1))).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void ventaDeProductoInactivoLanzaNoEncontrado() {
        sandwich.setActivo(false);
        alumnoValido();
        when(productoRepository.findById(10L)).thenReturn(Optional.of(sandwich));

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1))).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void ventaConProductoRestringidoLanzaError() {
        alumnoValido();
        when(productoRepository.findById(10L)).thenReturn(Optional.of(sandwich));
        when(restriccionRepository.existsByAlumnoIdAlumnoAndProductoIdProducto(1L, 10L)).thenReturn(true);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndCategoriaIdCategoria(1L, 3)).thenReturn(false);

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1)))
                .isInstanceOf(ProductoRestringidoException.class)
                .hasMessageContaining("Sándwich de pollo");
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void ventaConCategoriaRestringidaLanzaError() {
        alumnoValido();
        when(productoRepository.findById(10L)).thenReturn(Optional.of(sandwich));
        when(restriccionRepository.existsByAlumnoIdAlumnoAndProductoIdProducto(1L, 10L)).thenReturn(false);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndCategoriaIdCategoria(1L, 3)).thenReturn(true);

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1))).isInstanceOf(ProductoRestringidoException.class);
    }

    @Test
    void ventaSinStockSuficienteLanzaError() {
        alumnoValido();
        productoSinRestriccion(sandwich);

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 19))).isInstanceOf(StockInsuficienteException.class);
    }

    @Test
    void ventaConSaldoInsuficienteLanzaError() {
        billetera.setSaldo(new BigDecimal("3.00"));
        alumnoValido();
        productoSinRestriccion(sandwich);

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1))).isInstanceOf(SaldoInsuficienteException.class);
        assertThat(billetera.getSaldo()).isEqualByComparingTo("3.00");
    }

    @Test
    void ventaQueSuperaElLimiteDiarioLanzaError() {
        alumnoValido();
        productoSinRestriccion(sandwich);
        consumoDelDia("5.00");

        assertThatThrownBy(() -> ventaService.registrar(CAJERO, venta(10L, 1)))
                .isInstanceOf(LimiteDiarioExcedidoException.class)
                .hasMessageContaining("3.00");
        assertThat(sandwich.getStock()).isEqualTo(18);
    }

    @Test
    void obtenerVentaExistente() {
        Venta v = TestData.venta(100L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, sandwich, 1);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(v));

        assertThat(ventaService.obtener(100L).codigoAlumno()).isEqualTo(CODIGO);
    }

    @Test
    void obtenerVentaInexistenteLanzaNoEncontrado() {
        when(ventaRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.obtener(9L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void anularVentaDelDiaDevuelveSaldoYStock() {
        Venta v = TestData.venta(100L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, sandwich, 1);
        billetera.setSaldo(new BigDecimal("15.00"));
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(v));
        when(billeteraRepository.findByAlumnoIdAlumno(1L)).thenReturn(Optional.of(billetera));
        when(ventaRepository.save(v)).thenReturn(v);

        VentaResponse respuesta = ventaService.anular(100L, CAJERO);

        assertThat(respuesta.estado()).isEqualTo("ANULADA");
        assertThat(billetera.getSaldo()).isEqualByComparingTo("20.00");
        assertThat(sandwich.getStock()).isEqualTo(19);
        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepository).save(captor.capture());
        assertThat(captor.getValue().getTipo()).isEqualTo(TipoMovimiento.REEMBOLSO);
    }

    @Test
    void anularVentaYaAnuladaLanzaError() {
        Venta v = TestData.venta(100L, alumno, cajero, TestData.ahora(), EstadoVenta.ANULADA, sandwich, 1);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(v));

        assertThatThrownBy(() -> ventaService.anular(100L, CAJERO)).isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void anularVentaDeOtroDiaLanzaError() {
        Venta v = TestData.venta(100L, alumno, cajero, TestData.ahora().minusDays(1), EstadoVenta.PAGADA, sandwich, 1);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(v));

        assertThatThrownBy(() -> ventaService.anular(100L, CAJERO))
                .isInstanceOf(OperacionNoPermitidaException.class)
                .hasMessage("Solo se pueden anular ventas del mismo día");
    }

    @Test
    void anularVentaDeAlumnoSinBilleteraLanzaNoEncontrado() {
        Venta v = TestData.venta(100L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, sandwich, 1);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(v));
        when(billeteraRepository.findByAlumnoIdAlumno(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.anular(100L, CAJERO)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void listarConFechaBuscaSoloEseDia() {
        LocalDate fecha = LocalDate.of(2026, 12, 1);
        Venta v = TestData.venta(100L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, sandwich, 2);
        when(ventaRepository.findByFechaBetweenOrderByFechaDesc(
                LocalDateTime.of(2026, 12, 1, 0, 0), LocalDateTime.of(2026, 12, 1, 23, 59, 59, 999_999_000)))
                .thenReturn(List.of(v));

        List<VentaResponse> ventas = ventaService.listar(fecha);

        assertThat(ventas).hasSize(1);
        assertThat(ventas.get(0).idVenta()).isEqualTo(100L);
        assertThat(ventas.get(0).total()).isEqualByComparingTo("10.00");
        verify(ventaRepository, never()).findAllByOrderByFechaDesc();
    }

    @Test
    void listarSinFechaDevuelveTodasLasVentas() {
        Venta reciente = TestData.venta(101L, alumno, cajero, TestData.ahora(), EstadoVenta.PAGADA, sandwich, 1);
        Venta anterior = TestData.venta(100L, alumno, cajero, TestData.ahora().minusDays(1), EstadoVenta.ANULADA, sandwich, 1);
        when(ventaRepository.findAllByOrderByFechaDesc()).thenReturn(List.of(reciente, anterior));

        List<VentaResponse> ventas = ventaService.listar(null);

        assertThat(ventas).extracting(VentaResponse::idVenta).containsExactly(101L, 100L);
        verify(ventaRepository, never()).findByFechaBetweenOrderByFechaDesc(any(), any());
    }
}
