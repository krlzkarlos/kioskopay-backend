package com.kioscopay.service;

import com.kioscopay.TestData;
import com.kioscopay.dto.BilleteraResponse;
import com.kioscopay.dto.LimiteRequest;
import com.kioscopay.dto.MovimientoResponse;
import com.kioscopay.dto.RecargaRequest;
import com.kioscopay.entity.*;
import com.kioscopay.exception.AccesoDenegadoException;
import com.kioscopay.exception.OperacionNoPermitidaException;
import com.kioscopay.exception.PagoRechazadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.BilleteraRepository;
import com.kioscopay.repository.MovimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** CP10, CP11, CP13: HU07, HU08 y HU09. La pasarela de pagos es un stub (mock con respuesta fija). */
@ExtendWith(MockitoExtension.class)
class BilleteraServiceTest {

    private static final String CORREO = "padre@correo.com";

    @Mock private BilleteraRepository billeteraRepository;
    @Mock private MovimientoRepository movimientoRepository;
    @Mock private PasarelaPago pasarelaPago;

    private BilleteraService billeteraService;
    private Billetera billetera;

    @BeforeEach
    void setUp() {
        billeteraService = new BilleteraService(billeteraRepository, movimientoRepository, pasarelaPago, TestData.CLOCK);
        Alumno alumno = TestData.alumno(1L, TestData.usuario(1L, CORREO, Rol.PADRE));
        billetera = TestData.billetera(5L, alumno, "18.50", "8.00");
    }

    @Test
    void obtenerBilleteraDelHijo() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));

        BilleteraResponse respuesta = billeteraService.obtener(CORREO, 5L);

        assertThat(respuesta.saldo()).isEqualByComparingTo("18.50");
        assertThat(respuesta.alumno()).isEqualTo("Sofía Pérez");
    }

    @Test
    void obtenerBilleteraDeOtroPadreLanzaAccesoDenegado() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));

        assertThatThrownBy(() -> billeteraService.obtener("otro@correo.com", 5L)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void obtenerBilleteraInexistenteLanzaNoEncontrado() {
        when(billeteraRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> billeteraService.obtener(CORREO, 9L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void recargarConPagoAprobadoAumentaSaldoYRegistraMovimiento() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));
        when(pasarelaPago.cobrar(new BigDecimal("50.00"), "TARJETA"))
                .thenReturn(new PasarelaPago.ResultadoPago(true, "SIM-1", "Pago aprobado"));

        BilleteraResponse respuesta = billeteraService.recargar(CORREO, 5L, new RecargaRequest(new BigDecimal("50.00"), "TARJETA"));

        assertThat(respuesta.saldo()).isEqualByComparingTo("68.50");
        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepository).save(captor.capture());
        assertThat(captor.getValue().getTipo()).isEqualTo(TipoMovimiento.RECARGA);
        assertThat(captor.getValue().getSaldoResultante()).isEqualByComparingTo("68.50");
    }

    @Test
    void recargarMontoMenorAlMinimoLanzaError() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));

        assertThatThrownBy(() -> billeteraService.recargar(CORREO, 5L, new RecargaRequest(new BigDecimal("2.00"), "TARJETA")))
                .isInstanceOf(OperacionNoPermitidaException.class);
        verifyNoInteractions(pasarelaPago);
    }

    @Test
    void recargarMontoMayorAlMaximoLanzaError() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));

        assertThatThrownBy(() -> billeteraService.recargar(CORREO, 5L, new RecargaRequest(new BigDecimal("300.01"), "TARJETA")))
                .isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void recargarConPagoRechazadoNoCambiaElSaldo() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));
        when(pasarelaPago.cobrar(any(), any())).thenReturn(new PasarelaPago.ResultadoPago(false, null, "Tarjeta rechazada"));

        assertThatThrownBy(() -> billeteraService.recargar(CORREO, 5L, new RecargaRequest(new BigDecimal("20.00"), "TARJETA_RECHAZADA")))
                .isInstanceOf(PagoRechazadoException.class);
        assertThat(billetera.getSaldo()).isEqualByComparingTo("18.50");
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void movimientosPaginados() {
        Movimiento m = new Movimiento();
        m.setIdMovimiento(1L);
        m.setBilletera(billetera);
        m.setTipo(TipoMovimiento.RECARGA);
        m.setMonto(new BigDecimal("20.00"));
        m.setSaldoResultante(new BigDecimal("20.00"));
        m.setFecha(TestData.ahora());
        Pageable pageable = PageRequest.of(0, 10);
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));
        when(movimientoRepository.findByBilleteraIdBilleteraOrderByFechaDesc(5L, pageable)).thenReturn(new PageImpl<>(List.of(m)));

        Page<MovimientoResponse> pagina = billeteraService.movimientos(CORREO, 5L, pageable);

        assertThat(pagina.getContent()).hasSize(1);
        assertThat(pagina.getContent().get(0).tipo()).isEqualTo("RECARGA");
        assertThat(pagina.getContent().get(0).idVenta()).isNull();
    }

    @Test
    void actualizarLimiteDentroDelRango() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));
        when(billeteraRepository.save(billetera)).thenReturn(billetera);

        assertThat(billeteraService.actualizarLimite(CORREO, 5L, new LimiteRequest(new BigDecimal("15.00"))).limiteDiario())
                .isEqualByComparingTo("15.00");
    }

    @Test
    void actualizarLimiteMayorAlMaximoLanzaError() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));

        assertThatThrownBy(() -> billeteraService.actualizarLimite(CORREO, 5L, new LimiteRequest(new BigDecimal("60.00"))))
                .isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void actualizarLimiteMenorAlMinimoLanzaError() {
        when(billeteraRepository.findById(5L)).thenReturn(Optional.of(billetera));

        assertThatThrownBy(() -> billeteraService.actualizarLimite(CORREO, 5L, new LimiteRequest(new BigDecimal("0.50"))))
                .isInstanceOf(OperacionNoPermitidaException.class);
    }
}
