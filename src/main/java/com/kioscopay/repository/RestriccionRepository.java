package com.kioscopay.repository;

import com.kioscopay.entity.Restriccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestriccionRepository extends JpaRepository<Restriccion, Long> {

    List<Restriccion> findByAlumnoIdAlumno(Long idAlumno);

    /** Consulta derivada: ¿el producto está bloqueado para el alumno? (HU06, HU10). */
    boolean existsByAlumnoIdAlumnoAndProductoIdProducto(Long idAlumno, Long idProducto);

    boolean existsByAlumnoIdAlumnoAndCategoriaIdCategoria(Long idAlumno, Integer idCategoria);
}
