package com.kioscopay.service;

import com.kioscopay.TestData;
import com.kioscopay.dto.RestriccionRequest;
import com.kioscopay.dto.RestriccionResponse;
import com.kioscopay.entity.*;
import com.kioscopay.exception.AccesoDenegadoException;
import com.kioscopay.exception.RecursoDuplicadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.exception.SolicitudInvalidaException;
import com.kioscopay.repository.CategoriaRepository;
import com.kioscopay.repository.ProductoRepository;
import com.kioscopay.repository.RestriccionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** CP09: HU06. AlumnoService se simula con un mock. */
@ExtendWith(MockitoExtension.class)
class RestriccionServiceTest {

    private static final String CORREO = "padre@correo.com";

    @Mock private RestriccionRepository restriccionRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private AlumnoService alumnoService;

    private RestriccionService restriccionService;
    private Alumno alumno;
    private Categoria snacks;

    @BeforeEach
    void setUp() {
        restriccionService = new RestriccionService(restriccionRepository, productoRepository, categoriaRepository,
                alumnoService, TestData.CLOCK);
        alumno = TestData.alumno(1L, TestData.usuario(1L, CORREO, Rol.PADRE));
        snacks = TestData.categoria(4, "Snacks");
    }

    private Restriccion restriccion(long id, Alumno a) {
        Restriccion r = new Restriccion();
        r.setIdRestriccion(id);
        r.setAlumno(a);
        r.setCategoria(snacks);
        return r;
    }

    @Test
    void listarRestriccionesDelHijo() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.findByAlumnoIdAlumno(1L)).thenReturn(List.of(restriccion(1L, alumno)));

        List<RestriccionResponse> lista = restriccionService.listar(CORREO, 1L);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).tipo()).isEqualTo("CATEGORIA");
    }

    @Test
    void crearRestriccionPorProducto() {
        Producto galletas = TestData.producto(6L, snacks, "Galletas", "1.50", 40, 2);
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndProductoIdProducto(1L, 6L)).thenReturn(false);
        when(productoRepository.findById(6L)).thenReturn(Optional.of(galletas));
        when(restriccionRepository.save(any(Restriccion.class))).thenAnswer(inv -> inv.getArgument(0));

        RestriccionResponse respuesta = restriccionService.crear(CORREO, 1L, new RestriccionRequest(6L, null));

        assertThat(respuesta.tipo()).isEqualTo("PRODUCTO");
        assertThat(respuesta.nombre()).isEqualTo("Galletas");
    }

    @Test
    void crearRestriccionPorCategoria() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndCategoriaIdCategoria(1L, 4)).thenReturn(false);
        when(categoriaRepository.findById(4)).thenReturn(Optional.of(snacks));
        when(restriccionRepository.save(any(Restriccion.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(restriccionService.crear(CORREO, 1L, new RestriccionRequest(null, 4)).nombre()).isEqualTo("Snacks");
    }

    @Test
    void crearConProductoYCategoriaALaVezLanzaSolicitudInvalida() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);

        assertThatThrownBy(() -> restriccionService.crear(CORREO, 1L, new RestriccionRequest(6L, 4)))
                .isInstanceOf(SolicitudInvalidaException.class);
    }

    @Test
    void crearSinProductoNiCategoriaLanzaSolicitudInvalida() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);

        assertThatThrownBy(() -> restriccionService.crear(CORREO, 1L, new RestriccionRequest(null, null)))
                .isInstanceOf(SolicitudInvalidaException.class);
    }

    @Test
    void crearRestriccionDeProductoDuplicadaLanzaConflicto() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndProductoIdProducto(1L, 6L)).thenReturn(true);

        assertThatThrownBy(() -> restriccionService.crear(CORREO, 1L, new RestriccionRequest(6L, null)))
                .isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void crearRestriccionDeCategoriaDuplicadaLanzaConflicto() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndCategoriaIdCategoria(1L, 4)).thenReturn(true);

        assertThatThrownBy(() -> restriccionService.crear(CORREO, 1L, new RestriccionRequest(null, 4)))
                .isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void crearRestriccionDeProductoInexistenteLanzaNoEncontrado() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.existsByAlumnoIdAlumnoAndProductoIdProducto(1L, 99L)).thenReturn(false);
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restriccionService.crear(CORREO, 1L, new RestriccionRequest(99L, null)))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void eliminarRestriccionDelHijo() {
        Restriccion r = restriccion(3L, alumno);
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.findById(3L)).thenReturn(Optional.of(r));

        restriccionService.eliminar(CORREO, 1L, 3L);

        verify(restriccionRepository).delete(r);
    }

    @Test
    void eliminarRestriccionDeOtroAlumnoLanzaAccesoDenegado() {
        Alumno otro = TestData.alumno(2L, alumno.getPadre());
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.findById(3L)).thenReturn(Optional.of(restriccion(3L, otro)));

        assertThatThrownBy(() -> restriccionService.eliminar(CORREO, 1L, 3L)).isInstanceOf(AccesoDenegadoException.class);
        verify(restriccionRepository, never()).delete(any());
    }

    @Test
    void eliminarRestriccionInexistenteLanzaNoEncontrado() {
        when(alumnoService.buscarHijo(CORREO, 1L)).thenReturn(alumno);
        when(restriccionRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restriccionService.eliminar(CORREO, 1L, 3L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
