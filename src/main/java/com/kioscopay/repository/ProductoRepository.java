package com.kioscopay.repository;

import com.kioscopay.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Consulta derivada: búsqueda paginada de productos activos (HU05). */
    Page<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre, Pageable pageable);

    boolean existsByCategoriaIdCategoriaAndActivoTrue(Integer idCategoria);
}
