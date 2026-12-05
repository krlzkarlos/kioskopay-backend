package com.kioscopay.service;

import com.kioscopay.dto.CategoriaRequest;
import com.kioscopay.dto.CategoriaResponse;
import com.kioscopay.entity.Categoria;
import com.kioscopay.exception.OperacionNoPermitidaException;
import com.kioscopay.exception.RecursoDuplicadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.CategoriaRepository;
import com.kioscopay.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** HU04 Gestionar categorías de productos. */
@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<CategoriaResponse> listarActivas() {
        return categoriaRepository.findByActivoTrueOrderByNombreAsc().stream().map(CategoriaResponse::from).toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new RecursoDuplicadoException("La categoría ya existe");
        }
        Categoria categoria = new Categoria(nombre);
        categoria.setActivo(true);
        return CategoriaResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Integer idCategoria, CategoriaRequest request) {
        Categoria categoria = buscar(idCategoria);
        String nombre = request.nombre().trim();
        if (!categoria.getNombre().equalsIgnoreCase(nombre) && categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new RecursoDuplicadoException("La categoría ya existe");
        }
        categoria.setNombre(nombre);
        return CategoriaResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public void desactivar(Integer idCategoria) {
        Categoria categoria = buscar(idCategoria);
        if (productoRepository.existsByCategoriaIdCategoriaAndActivoTrue(idCategoria)) {
            throw new OperacionNoPermitidaException("No se puede desactivar una categoría con productos activos");
        }
        categoria.setActivo(false);
        categoriaRepository.save(categoria);
    }

    Categoria buscar(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
    }
}
