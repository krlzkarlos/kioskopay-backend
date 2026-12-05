package com.kioscopay.service;

import com.kioscopay.TestData;
import com.kioscopay.dto.CategoriaRequest;
import com.kioscopay.dto.CategoriaResponse;
import com.kioscopay.entity.Categoria;
import com.kioscopay.exception.OperacionNoPermitidaException;
import com.kioscopay.exception.RecursoDuplicadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.CategoriaRepository;
import com.kioscopay.repository.ProductoRepository;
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

/** CP06: HU04. */
@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock private CategoriaRepository categoriaRepository;
    @Mock private ProductoRepository productoRepository;

    private CategoriaService categoriaService;

    @BeforeEach
    void setUp() {
        categoriaService = new CategoriaService(categoriaRepository, productoRepository);
    }

    @Test
    void listarActivasDevuelveCategorias() {
        when(categoriaRepository.findByActivoTrueOrderByNombreAsc()).thenReturn(List.of(TestData.categoria(1, "Frutas")));

        assertThat(categoriaService.listarActivas()).extracting(CategoriaResponse::nombre).containsExactly("Frutas");
    }

    @Test
    void crearCategoriaNueva() {
        when(categoriaRepository.existsByNombreIgnoreCase("Frutas")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoriaResponse respuesta = categoriaService.crear(new CategoriaRequest(" Frutas "));

        assertThat(respuesta.nombre()).isEqualTo("Frutas");
        assertThat(respuesta.activo()).isTrue();
    }

    @Test
    void crearCategoriaDuplicadaLanzaConflicto() {
        when(categoriaRepository.existsByNombreIgnoreCase("Frutas")).thenReturn(true);

        assertThatThrownBy(() -> categoriaService.crear(new CategoriaRequest("Frutas")))
                .isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void actualizarConElMismoNombreNoValidaDuplicado() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(TestData.categoria(1, "Frutas")));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(categoriaService.actualizar(1, new CategoriaRequest("FRUTAS")).nombre()).isEqualTo("FRUTAS");
        verify(categoriaRepository, never()).existsByNombreIgnoreCase(any());
    }

    @Test
    void actualizarAUnNombreExistenteLanzaConflicto() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(TestData.categoria(1, "Frutas")));
        when(categoriaRepository.existsByNombreIgnoreCase("Bebidas")).thenReturn(true);

        assertThatThrownBy(() -> categoriaService.actualizar(1, new CategoriaRequest("Bebidas")))
                .isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void actualizarCategoriaInexistenteLanzaNoEncontrado() {
        when(categoriaRepository.findById(9)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoriaService.actualizar(9, new CategoriaRequest("X")))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void desactivarCategoriaSinProductos() {
        Categoria categoria = TestData.categoria(1, "Frutas");
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
        when(productoRepository.existsByCategoriaIdCategoriaAndActivoTrue(1)).thenReturn(false);

        categoriaService.desactivar(1);

        assertThat(categoria.isActivo()).isFalse();
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void desactivarCategoriaConProductosActivosLanzaOperacionNoPermitida() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(TestData.categoria(1, "Frutas")));
        when(productoRepository.existsByCategoriaIdCategoriaAndActivoTrue(1)).thenReturn(true);

        assertThatThrownBy(() -> categoriaService.desactivar(1)).isInstanceOf(OperacionNoPermitidaException.class);
    }
}
