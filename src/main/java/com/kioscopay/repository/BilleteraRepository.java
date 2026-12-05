package com.kioscopay.repository;

import com.kioscopay.entity.Billetera;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BilleteraRepository extends JpaRepository<Billetera, Long> {

    Optional<Billetera> findByAlumnoIdAlumno(Long idAlumno);
}
