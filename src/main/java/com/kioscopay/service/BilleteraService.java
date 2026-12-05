package com.kioscopay.service;

import com.kioscopay.dto.BilleteraResponse;
import com.kioscopay.dto.LimiteRequest;
import com.kioscopay.dto.MovimientoResponse;
import com.kioscopay.dto.RecargaRequest;
import com.kioscopay.entity.Billetera;
import com.kioscopay.entity.Movimiento;
import com.kioscopay.entity.TipoMovimiento;
import com.kioscopay.exception.AccesoDenegadoException;
import com.kioscopay.exception.OperacionNoPermitidaException;
import com.kioscopay.exception.PagoRechazadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.BilleteraRepository;
import com.kioscopay.repository.MovimientoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;

/** HU07 Recargar saldo, HU08 Consultar saldo y movimientos, HU09 Configurar límite diario. */
@Service
@Transactional(readOnly = true)
public class BilleteraService {

    private static final Logger log = LoggerFactory.getLogger(BilleteraService.class);
    static final BigDecimal RECARGA_MINIMA = new BigDecimal("5.00");
    static final BigDecimal RECARGA_MAXIMA = new BigDecimal("300.00");
    static final BigDecimal LIMITE_MINIMO = new BigDecimal("1.00");
    static final BigDecimal LIMITE_MAXIMO = new BigDecimal("50.00");

    private final BilleteraRepository billeteraRepository;
    private final MovimientoRepository movimientoRepository;
    private final PasarelaPago pasarelaPago;
    private final Clock clock;

    public BilleteraService(BilleteraRepository billeteraRepository, MovimientoRepository movimientoRepository,
                            PasarelaPago pasarelaPago, Clock clock) {
        this.billeteraRepository = billeteraRepository;
        this.movimientoRepository = movimientoRepository;
        this.pasarelaPago = pasarelaPago;
        this.clock = clock;
    }

    public BilleteraResponse obtener(String correoPadre, Long idBilletera) {
        return BilleteraResponse.from(buscarBilleteraDelPadre(correoPadre, idBilletera));
    }

    @Transactional
    public BilleteraResponse recargar(String correoPadre, Long idBilletera, RecargaRequest request) {
        Billetera billetera = buscarBilleteraDelPadre(correoPadre, idBilletera);
        BigDecimal monto = request.monto();
        if (fueraDeRango(monto, RECARGA_MINIMA, RECARGA_MAXIMA)) {
            throw new OperacionNoPermitidaException("El monto de recarga debe estar entre S/ 5.00 y S/ 300.00");
        }
        PasarelaPago.ResultadoPago resultado = pasarelaPago.cobrar(monto, request.medioPago());
        if (!resultado.aprobado()) {
            throw new PagoRechazadoException("Pago rechazado: " + resultado.mensaje());
        }

        billetera.setSaldo(billetera.getSaldo().add(monto));
        billetera.setFechaActualizacion(LocalDateTime.now(clock));
        billeteraRepository.save(billetera);

        Movimiento movimiento = new Movimiento();
        movimiento.setBilletera(billetera);
        movimiento.setTipo(TipoMovimiento.RECARGA);
        movimiento.setMonto(monto);
        movimiento.setSaldoResultante(billetera.getSaldo());
        movimiento.setFecha(LocalDateTime.now(clock));
        movimientoRepository.save(movimiento);

        log.info("Recarga de S/ {} a la billetera {} (operación {})", monto, idBilletera, resultado.codigoOperacion());
        return BilleteraResponse.from(billetera);
    }

    public Page<MovimientoResponse> movimientos(String correoPadre, Long idBilletera, Pageable pageable) {
        buscarBilleteraDelPadre(correoPadre, idBilletera);
        return movimientoRepository.findByBilleteraIdBilleteraOrderByFechaDesc(idBilletera, pageable)
                .map(MovimientoResponse::from);
    }

    @Transactional
    public BilleteraResponse actualizarLimite(String correoPadre, Long idBilletera, LimiteRequest request) {
        Billetera billetera = buscarBilleteraDelPadre(correoPadre, idBilletera);
        if (fueraDeRango(request.limiteDiario(), LIMITE_MINIMO, LIMITE_MAXIMO)) {
            throw new OperacionNoPermitidaException("El límite diario debe estar entre S/ 1.00 y S/ 50.00");
        }
        billetera.setLimiteDiario(request.limiteDiario());
        billetera.setFechaActualizacion(LocalDateTime.now(clock));
        log.info("Límite diario de la billetera {} actualizado a S/ {}", idBilletera, request.limiteDiario());
        return BilleteraResponse.from(billeteraRepository.save(billetera));
    }

    /** Devuelve la billetera solo si el alumno es hijo del padre autenticado; si no, 403. */
    Billetera buscarBilleteraDelPadre(String correoPadre, Long idBilletera) {
        Billetera billetera = billeteraRepository.findById(idBilletera)
                .orElseThrow(() -> new RecursoNoEncontradoException("Billetera no encontrada"));
        if (!billetera.getAlumno().getPadre().getCorreo().equalsIgnoreCase(correoPadre)) {
            throw new AccesoDenegadoException("La billetera no pertenece a un hijo del usuario autenticado");
        }
        return billetera;
    }

    private static boolean fueraDeRango(BigDecimal valor, BigDecimal minimo, BigDecimal maximo) {
        return valor.compareTo(minimo) < 0 || valor.compareTo(maximo) > 0;
    }
}
