package com.kioscopay.service;

import com.kioscopay.TestData;
import com.kioscopay.dto.ProductoRequest;
import com.kioscopay.dto.ProductoResponse;
import com.kioscopay.entity.Categoria;
import com.kioscopay.entity.Producto;
import com.kioscopay.exception.OperacionNoPermitidaException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.CategoriaRepository;
import com.kioscopay.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

/** CP07, CP08: HU05. */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock private ProductoRepository productoRepository;
    @Mock private CategoriaRepository categoriaRepository;

    private ProductoService productoService;
    private Categoria frutas;

    @BeforeEach
    void setUp() {
        productoService = new ProductoService(productoRepository, categoriaRepository);
        frutas = TestData.categoria(1, "Frutas");
    }

    private static ProductoRequest request(String precio, int stock, int octogonos) {
        return new ProductoRequest(1, "Ensalada de frutas", new BigDecimal(precio), stock, octogonos);
    }

    @Test
    void buscarSinNombreUsaFiltroVacio() {
        Pageable pageable = PageRequest.of(0, 10);
        Producto p = TestData.producto(1L, frutas, "Plátano", "1.00", 40, 0);
        when(productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue("", pageable)).thenReturn(new PageImpl<>(List.of(p)));

        assertThat(productoService.buscar(null, pageable).getContent()).extracting(ProductoResponse::nombre).containsExactly("Plátano");
    }

    @Test
    void crearProductoSinOctogonosEsSaludable() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(frutas));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse respuesta = productoService.crear(request("3.50", 25, 0));

        assertThat(respuesta.esSaludable()).isTrue();
        assertThat(respuesta.activo()).isTrue();
    }

    @Test
    void crearProductoConOctogonosNoEsSaludable() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(frutas));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(productoService.crear(request("1.50", 40, 2)).esSaludable()).isFalse();
    }

    @Test
    void crearProductoConPrecioCeroLanzaError() {
        assertThatThrownBy(() -> productoService.crear(request("0.00", 10, 0))).isInstanceOf(OperacionNoPermitidaException.class);
        verifyNoInteractions(productoRepository);
    }

    @Test
    void crearProductoConStockNegativoLanzaError() {
        assertThatThrownBy(() -> productoService.crear(request("1.00", -1, 0))).isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void crearProductoConMasDeCuatroOctogonosLanzaError() {
        assertThatThrownBy(() -> productoService.crear(request("1.00", 1, 5))).isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void crearProductoConOctogonosNegativosLanzaError() {
        assertThatThrownBy(() -> productoService.crear(request("1.00", 1, -1))).isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void crearProductoConCategoriaInexistenteLanzaNoEncontrado() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.crear(request("1.00", 1, 0))).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void actualizarProductoExistente() {
        Producto existente = TestData.producto(7L, frutas, "Viejo", "1.00", 1, 0);
        when(productoRepository.findById(7L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(frutas));
        when(productoRepository.save(existente)).thenReturn(existente);

        ProductoResponse respuesta = productoService.actualizar(7L, request("4.00", 12, 1));

        assertThat(respuesta.nombre()).isEqualTo("Ensalada de frutas");
        assertThat(respuesta.precio()).isEqualByComparingTo("4.00");
        assertThat(respuesta.esSaludable()).isFalse();
    }

    @Test
    void obtenerProductoInexistenteLanzaNoEncontrado() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.obtener(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void obtenerProductoExistente() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(TestData.producto(1L, frutas, "Plátano", "1.00", 40, 0)));

        assertThat(productoService.obtener(1L).categoria()).isEqualTo("Frutas");
    }

    @Test
    void desactivarProducto() {
        Producto producto = TestData.producto(1L, frutas, "Plátano", "1.00", 40, 0);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        productoService.desactivar(1L);

        assertThat(producto.isActivo()).isFalse();
        verify(productoRepository).save(producto);
    }
}
