package com.kioscopay.repository;

import com.kioscopay.entity.Alumno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    /** Consulta derivada: identificar al alumno en el punto de venta (HU10). */
    Optional<Alumno> findByCodigoAlumno(String codigoAlumno);

    /** Consulta derivada: hijos del padre autenticado (HU03). */
    List<Alumno> findByPadreIdUsuario(Long idPadre);

    boolean existsByCodigoAlumno(String codigoAlumno);
}
