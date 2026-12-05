package com.kioscopay.service;

import com.kioscopay.dto.ProductoRequest;
import com.kioscopay.dto.ProductoResponse;
import com.kioscopay.entity.Categoria;
import com.kioscopay.entity.Producto;
import com.kioscopay.exception.OperacionNoPermitidaException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.CategoriaRepository;
import com.kioscopay.repository.ProductoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** HU05 Gestionar productos (precio, stock y octógonos según la Ley N.° 30021). */
@Service
@Transactional(readOnly = true)
public class ProductoService {

    static final int MAX_OCTOGONOS = 4;

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public Page<ProductoResponse> buscar(String nombre, Pageable pageable) {
        String filtro = nombre == null ? "" : nombre.trim();
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(filtro, pageable).map(ProductoResponse::from);
    }

    public ProductoResponse obtener(Long idProducto) {
        return ProductoResponse.from(buscarProducto(idProducto));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        Producto producto = new Producto();
        producto.setActivo(true);
        aplicarDatos(producto, request);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long idProducto, ProductoRequest request) {
        Producto producto = buscarProducto(idProducto);
        aplicarDatos(producto, request);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public void desactivar(Long idProducto) {
        Producto producto = buscarProducto(idProducto);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    /** Regla: 0 octógonos = saludable; 1 o más = no saludable. */
    static boolean esSaludable(int octogonos) {
        return octogonos == 0;
    }

    private void aplicarDatos(Producto producto, ProductoRequest request) {
        validar(request);
        Categoria categoria = categoriaRepository.findById(request.idCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
        producto.setCategoria(categoria);
        producto.setNombre(request.nombre().trim());
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());
        producto.setOctogonos(request.octogonos());
        producto.setEsSaludable(esSaludable(request.octogonos()));
    }

    private void validar(ProductoRequest request) {
        if (request.precio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new OperacionNoPermitidaException("El precio debe ser mayor a 0");
        }
        if (request.stock() < 0) {
            throw new OperacionNoPermitidaException("El stock no puede ser negativo");
        }
        if (request.octogonos() < 0 || request.octogonos() > MAX_OCTOGONOS) {
            throw new OperacionNoPermitidaException("Los octógonos deben estar entre 0 y 4");
        }
    }

    private Producto buscarProducto(Long idProducto) {
        return productoRepository.findById(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }
}
