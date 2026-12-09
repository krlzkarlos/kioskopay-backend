package com.kioscopay.service;

import com.kioscopay.dto.ItemVentaRequest;
import com.kioscopay.dto.VentaRequest;
import com.kioscopay.dto.VentaResponse;
import com.kioscopay.entity.*;
import com.kioscopay.exception.*;
import com.kioscopay.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HU10 Registrar venta y HU11 Anular venta.
 * Reglas de HU10: alumno activo, sin productos restringidos, stock suficiente, saldo suficiente
 * y consumo del día dentro del límite diario.
 */
@Service
@Transactional(readOnly = true)
public class VentaService {

    private static final Logger log = LoggerFactory.getLogger(VentaService.class);

    private final VentaRepository ventaRepository;
    private final AlumnoRepository alumnoRepository;
    private final BilleteraRepository billeteraRepository;
    private final ProductoRepository productoRepository;
    private final RestriccionRepository restriccionRepository;
    private final MovimientoRepository movimientoRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    public VentaService(VentaRepository ventaRepository, AlumnoRepository alumnoRepository,
                        BilleteraRepository billeteraRepository, ProductoRepository productoRepository,
                        RestriccionRepository restriccionRepository, MovimientoRepository movimientoRepository,
                        UsuarioRepository usuarioRepository, Clock clock) {
        this.ventaRepository = ventaRepository;
        this.alumnoRepository = alumnoRepository;
        this.billeteraRepository = billeteraRepository;
        this.productoRepository = productoRepository;
        this.restriccionRepository = restriccionRepository;
        this.movimientoRepository = movimientoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    public List<VentaResponse> listar(LocalDate fecha) {
        List<Venta> ventas;
        if (fecha != null) {
            LocalDateTime inicio = fecha.atStartOfDay();
            LocalDateTime fin = inicio.plusDays(1).minusNanos(1_000);
            ventas = ventaRepository.findByFechaBetweenOrderByFechaDesc(inicio, fin);
        } else {
            ventas = ventaRepository.findAllByOrderByFechaDesc();
        }
        return ventas.stream().map(VentaResponse::from).toList();
    }

    @Transactional
    public VentaResponse registrar(String correoCajero, VentaRequest request) {
        Usuario cajero = usuarioRepository.findByCorreo(correoCajero)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cajero no encontrado"));
        Alumno alumno = alumnoRepository.findByCodigoAlumno(request.codigoAlumno().trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un alumno con el código " + request.codigoAlumno()));
        if (!alumno.isActivo()) {
            throw new OperacionNoPermitidaException("El alumno está inactivo");
        }
        Billetera billetera = billeteraRepository.findByAlumnoIdAlumno(alumno.getIdAlumno())
                .orElseThrow(() -> new RecursoNoEncontradoException("El alumno no tiene billetera"));

        Venta venta = new Venta();
        venta.setAlumno(alumno);
        venta.setCajero(cajero);
        venta.setEstado(EstadoVenta.PAGADA);
        venta.setFecha(LocalDateTime.now(clock));

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> item : agruparItems(request).entrySet()) {
            Producto producto = productoRepository.findById(item.getKey())
                    .filter(Producto::isActivo)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + item.getKey()));
            validarRestriccion(alumno, producto);
            int cantidad = item.getValue();
            if (producto.getStock() < cantidad) {
                throw new StockInsuficienteException("Stock insuficiente de " + producto.getNombre()
                        + " (disponible: " + producto.getStock() + ")");
            }
            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);
            venta.agregarDetalle(detalle);
            total = total.add(subtotal);
        }

        if (billetera.getSaldo().compareTo(total) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente. Saldo: S/ " + billetera.getSaldo() + ", total: S/ " + total);
        }
        BigDecimal consumoHoy = consumoDelDia(alumno.getIdAlumno());
        if (consumoHoy.add(total).compareTo(billetera.getLimiteDiario()) > 0) {
            BigDecimal disponible = billetera.getLimiteDiario().subtract(consumoHoy).max(BigDecimal.ZERO);
            throw new LimiteDiarioExcedidoException("Supera el límite diario. Disponible hoy: S/ " + disponible);
        }

        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() - detalle.getCantidad());
            productoRepository.save(producto);
        }
        venta.setTotal(total);
        Venta guardada = ventaRepository.save(venta);

        billetera.setSaldo(billetera.getSaldo().subtract(total));
        billetera.setFechaActualizacion(LocalDateTime.now(clock));
        billeteraRepository.save(billetera);
        registrarMovimiento(billetera, guardada, TipoMovimiento.CONSUMO, total);

        log.info("Venta {} registrada: alumno {}, total S/ {}, cajero {}", guardada.getIdVenta(),
                alumno.getCodigoAlumno(), total, correoCajero);
        return VentaResponse.from(guardada);
    }

    public VentaResponse obtener(Long idVenta) {
        return VentaResponse.from(buscarVenta(idVenta));
    }

    @Transactional
    public VentaResponse anular(Long idVenta, String correoCajero) {
        Venta venta = buscarVenta(idVenta);
        if (venta.getEstado() == EstadoVenta.ANULADA) {
            throw new OperacionNoPermitidaException("La venta ya está anulada");
        }
        if (!venta.getFecha().toLocalDate().equals(LocalDate.now(clock))) {
            throw new OperacionNoPermitidaException("Solo se pueden anular ventas del mismo día");
        }
        venta.setEstado(EstadoVenta.ANULADA);
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }
        Billetera billetera = billeteraRepository.findByAlumnoIdAlumno(venta.getAlumno().getIdAlumno())
                .orElseThrow(() -> new RecursoNoEncontradoException("El alumno no tiene billetera"));
        billetera.setSaldo(billetera.getSaldo().add(venta.getTotal()));
        billetera.setFechaActualizacion(LocalDateTime.now(clock));
        billeteraRepository.save(billetera);
        registrarMovimiento(billetera, venta, TipoMovimiento.REEMBOLSO, venta.getTotal());

        Venta guardada = ventaRepository.save(venta);
        log.info("Venta {} anulada por {}; se devolvieron S/ {}", idVenta, correoCajero, venta.getTotal());
        return VentaResponse.from(guardada);
    }

    /** Suma las ventas PAGADAS del alumno en el día actual (zona horaria de Lima). */
    BigDecimal consumoDelDia(Long idAlumno) {
        LocalDateTime inicio = LocalDate.now(clock).atStartOfDay();
        LocalDateTime fin = inicio.plusDays(1).minusNanos(1_000);
        BigDecimal consumo = ventaRepository.totalPorAlumnoYRango(idAlumno, EstadoVenta.PAGADA, inicio, fin);
        return consumo == null ? BigDecimal.ZERO : consumo;
    }

    private void validarRestriccion(Alumno alumno, Producto producto) {
        boolean bloqueadoProducto = restriccionRepository
                .existsByAlumnoIdAlumnoAndProductoIdProducto(alumno.getIdAlumno(), producto.getIdProducto());
        boolean bloqueadaCategoria = restriccionRepository
                .existsByAlumnoIdAlumnoAndCategoriaIdCategoria(alumno.getIdAlumno(), producto.getCategoria().getIdCategoria());
        if (bloqueadoProducto || bloqueadaCategoria) {
            throw new ProductoRestringidoException("El producto " + producto.getNombre() + " está bloqueado para el alumno");
        }
    }

    /** Si el mismo producto llega dos veces, se suman sus cantidades. */
    private static Map<Long, Integer> agruparItems(VentaRequest request) {
        Map<Long, Integer> agrupado = new LinkedHashMap<>();
        for (ItemVentaRequest item : request.items()) {
            agrupado.merge(item.idProducto(), item.cantidad(), Integer::sum);
        }
        return agrupado;
    }

    private void registrarMovimiento(Billetera billetera, Venta venta, TipoMovimiento tipo, BigDecimal monto) {
        Movimiento movimiento = new Movimiento();
        movimiento.setBilletera(billetera);
        movimiento.setVenta(venta);
        movimiento.setTipo(tipo);
        movimiento.setMonto(monto);
        movimiento.setSaldoResultante(billetera.getSaldo());
        movimiento.setFecha(LocalDateTime.now(clock));
        movimientoRepository.save(movimiento);
    }

    private Venta buscarVenta(Long idVenta) {
        return ventaRepository.findById(idVenta)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta no encontrada"));
    }
}