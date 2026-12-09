package com.kioscopay.repository;

import com.kioscopay.entity.EstadoVenta;
import com.kioscopay.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    /** @Query (JPQL): consumo del alumno en un rango, para validar el límite diario (HU10). */
    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v "
            + "WHERE v.alumno.idAlumno = :idAlumno AND v.estado = :estado "
            + "AND v.fecha BETWEEN :inicio AND :fin")
    BigDecimal totalPorAlumnoYRango(@Param("idAlumno") Long idAlumno,
                                    @Param("estado") EstadoVenta estado,
                                    @Param("inicio") LocalDateTime inicio,
                                    @Param("fin") LocalDateTime fin);

    /** Consulta derivada: compras del alumno en un rango de fechas (HU12). */
    List<Venta> findByAlumnoIdAlumnoAndFechaBetweenOrderByFechaDesc(Long idAlumno, LocalDateTime inicio, LocalDateTime fin);

    /** Consulta derivada: ventas del día por estado (HU12, reporte del administrador). */
    List<Venta> findByEstadoAndFechaBetween(EstadoVenta estado, LocalDateTime inicio, LocalDateTime fin);

    /** Listado general de ventas ordenado de la más reciente a la más antigua. */
    List<Venta> findAllByOrderByFechaDesc();

    /** Listado de ventas de una fecha específica ordenado de la más reciente a la más antigua. */
    List<Venta> findByFechaBetweenOrderByFechaDesc(LocalDateTime inicio, LocalDateTime fin);
}