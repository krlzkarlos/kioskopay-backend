package com.kioscopay.repository;

import com.kioscopay.entity.Movimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    /** Consulta derivada: movimientos del más reciente al más antiguo, paginados (HU08). */
    Page<Movimiento> findByBilleteraIdBilleteraOrderByFechaDesc(Long idBilletera, Pageable pageable);
}
