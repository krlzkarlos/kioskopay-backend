package com.kioscopay.dto;

import com.kioscopay.entity.Alumno;
import com.kioscopay.entity.Billetera;

import java.math.BigDecimal;

public record AlumnoResponse(Long idAlumno, String codigoAlumno, String nombres, String apellidos, String grado,
                             String seccion, boolean activo, Long idBilletera, BigDecimal saldo, BigDecimal limiteDiario) {

    public static AlumnoResponse from(Alumno a, Billetera b) {
        return new AlumnoResponse(a.getIdAlumno(), a.getCodigoAlumno(), a.getNombres(), a.getApellidos(), a.getGrado(),
                a.getSeccion(), a.isActivo(),
                b == null ? null : b.getIdBilletera(),
                b == null ? null : b.getSaldo(),
                b == null ? null : b.getLimiteDiario());
    }
}
