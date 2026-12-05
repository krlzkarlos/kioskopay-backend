package com.kioscopay.service;

import com.kioscopay.TestData;
import com.kioscopay.dto.AlumnoRequest;
import com.kioscopay.dto.AlumnoResponse;
import com.kioscopay.entity.Alumno;
import com.kioscopay.entity.Billetera;
import com.kioscopay.entity.Rol;
import com.kioscopay.entity.Usuario;
import com.kioscopay.exception.AccesoDenegadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.AlumnoRepository;
import com.kioscopay.repository.BilleteraRepository;
import com.kioscopay.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** CP04, CP05: HU03. */
@ExtendWith(MockitoExtension.class)
class AlumnoServiceTest {

    private static final String CORREO = "padre@correo.com";

    @Mock private AlumnoRepository alumnoRepository;
    @Mock private BilleteraRepository billeteraRepository;
    @Mock private UsuarioRepository usuarioRepository;

    private AlumnoService alumnoService;
    private Usuario padre;

    @BeforeEach
    void setUp() {
        alumnoService = new AlumnoService(alumnoRepository, billeteraRepository, usuarioRepository, TestData.CLOCK);
        padre = TestData.usuario(1L, CORREO, Rol.PADRE);
    }

    @Test
    void registrarHijoCreaBilleteraConSaldoCeroYLimitePorDefecto() {
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(padre));
        when(alumnoRepository.count()).thenReturn(0L);
        when(alumnoRepository.existsByCodigoAlumno("AL-2026-0001")).thenReturn(false);
        when(alumnoRepository.save(any(Alumno.class))).thenAnswer(inv -> {
            Alumno a = inv.getArgument(0);
            a.setIdAlumno(1L);
            return a;
        });
        when(billeteraRepository.save(any(Billetera.class))).thenAnswer(inv -> {
            Billetera b = inv.getArgument(0);
            b.setIdBilletera(5L);
            return b;
        });

        AlumnoResponse respuesta = alumnoService.registrar(CORREO, new AlumnoRequest("Sofía", "Pérez", "3.º Primaria", "a"));

        assertThat(respuesta.codigoAlumno()).isEqualTo("AL-2026-0001");
        assertThat(respuesta.seccion()).isEqualTo("A");
        assertThat(respuesta.saldo()).isEqualByComparingTo("0.00");
        assertThat(respuesta.limiteDiario()).isEqualByComparingTo(AlumnoService.LIMITE_POR_DEFECTO);
        assertThat(respuesta.idBilletera()).isEqualTo(5L);
    }

    @Test
    void registrarConPadreInexistenteLanzaNoEncontrado() {
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alumnoService.registrar(CORREO, new AlumnoRequest("Sofía", "Pérez", "3.º", "A")))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void generarCodigoSaltaCodigosExistentes() {
        when(alumnoRepository.count()).thenReturn(1L);
        when(alumnoRepository.existsByCodigoAlumno("AL-2026-0002")).thenReturn(true);
        when(alumnoRepository.existsByCodigoAlumno("AL-2026-0003")).thenReturn(false);

        assertThat(alumnoService.generarCodigo()).isEqualTo("AL-2026-0003");
    }

    @Test
    void listarMisHijosDevuelveHijosConSaldo() {
        Alumno hijo = TestData.alumno(1L, padre);
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(padre));
        when(alumnoRepository.findByPadreIdUsuario(1L)).thenReturn(List.of(hijo));
        when(billeteraRepository.findByAlumnoIdAlumno(1L))
                .thenReturn(Optional.of(TestData.billetera(5L, hijo, "18.50", "8.00")));

        List<AlumnoResponse> hijos = alumnoService.listarMisHijos(CORREO);

        assertThat(hijos).hasSize(1);
        assertThat(hijos.get(0).saldo()).isEqualByComparingTo(new BigDecimal("18.50"));
    }

    @Test
    void obtenerHijoSinBilleteraDevuelveSaldoNulo() {
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(TestData.alumno(1L, padre)));
        when(billeteraRepository.findByAlumnoIdAlumno(1L)).thenReturn(Optional.empty());

        AlumnoResponse respuesta = alumnoService.obtener(CORREO, 1L);

        assertThat(respuesta.idAlumno()).isEqualTo(1L);
        assertThat(respuesta.saldo()).isNull();
    }

    @Test
    void obtenerAlumnoDeOtroPadreLanzaAccesoDenegado() {
        Usuario otroPadre = TestData.usuario(2L, "otro@correo.com", Rol.PADRE);
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(TestData.alumno(1L, otroPadre)));

        assertThatThrownBy(() -> alumnoService.obtener(CORREO, 1L)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void buscarAlumnoInexistenteLanzaNoEncontrado() {
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alumnoService.buscarHijo(CORREO, 99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
