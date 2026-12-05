package com.kioscopay.repository;

import com.kioscopay.TestData;
import com.kioscopay.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Prueba de integración del repositorio con H2 en memoria (doble de prueba "fake"). */
@DataJpaTest
class VentaRepositoryTest {

    @Autowired private TestEntityManager em;
    @Autowired private VentaRepository ventaRepository;
    @Autowired private AlumnoRepository alumnoRepository;

    private Alumno alumno;
    private Usuario cajero;
    private Producto sandwich;

    @BeforeEach
    void setUp() {
        Rol rolPadre = em.persist(new Rol(Rol.PADRE));
        Rol rolCajero = em.persist(new Rol(Rol.CAJERO));
        Usuario padre = nuevoUsuario(rolPadre, "padre@correo.com", "11111111");
        cajero = nuevoUsuario(rolCajero, "cajero@correo.com", "22222222");

        alumno = new Alumno();
        alumno.setPadre(padre);
        alumno.setCodigoAlumno("AL-2026-0001");
        alumno.setNombres("Sofía");
        alumno.setApellidos("Pérez");
        alumno.setGrado("3.º Primaria");
        alumno.setSeccion("A");
        em.persist(alumno);

        Categoria categoria = em.persist(new Categoria("Sándwiches"));
        sandwich = new Producto();
        sandwich.setCategoria(categoria);
        sandwich.setNombre("Sándwich de pollo");
        sandwich.setPrecio(new BigDecimal("5.00"));
        sandwich.setStock(10);
        sandwich.setEsSaludable(true);
        em.persist(sandwich);
    }

    private Usuario nuevoUsuario(Rol rol, String correo, String dni) {
        Usuario u = new Usuario();
        u.setRol(rol);
        u.setNombres("Nombre");
        u.setApellidos("Apellido");
        u.setDni(dni);
        u.setCorreo(correo);
        u.setPasswordHash("hash");
        u.setFechaRegistro(LocalDateTime.now());
        return em.persist(u);
    }

    private void nuevaVenta(LocalDateTime fecha, EstadoVenta estado, int cantidad) {
        Venta venta = TestData.venta(0L, alumno, cajero, fecha, estado, sandwich, cantidad);
        venta.setIdVenta(null); // el id lo genera la base de datos
        em.persist(venta);
    }

    @Test
    void totalPorAlumnoYRangoSumaSoloVentasPagadasDelDia() {
        LocalDate hoy = LocalDate.of(2026, 12, 1);
        nuevaVenta(hoy.atTime(9, 0), EstadoVenta.PAGADA, 1);
        nuevaVenta(hoy.atTime(10, 30), EstadoVenta.PAGADA, 2);
        nuevaVenta(hoy.atTime(11, 0), EstadoVenta.ANULADA, 1);
        nuevaVenta(hoy.minusDays(1).atTime(10, 0), EstadoVenta.PAGADA, 3);
        em.flush();

        BigDecimal total = ventaRepository.totalPorAlumnoYRango(alumno.getIdAlumno(), EstadoVenta.PAGADA,
                hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay().minusNanos(1_000));

        assertThat(total).isEqualByComparingTo("15.00");
    }

    @Test
    void consultaDerivadaPorCodigoDeAlumno() {
        assertThat(alumnoRepository.findByCodigoAlumno("AL-2026-0001")).isPresent();
        assertThat(alumnoRepository.findByCodigoAlumno("AL-2026-9999")).isEmpty();
    }
}
