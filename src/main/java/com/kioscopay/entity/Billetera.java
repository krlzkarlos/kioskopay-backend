package com.kioscopay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "billetera")
@Getter
@Setter
@NoArgsConstructor
public class Billetera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_billetera")
    private Long idBilletera;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_alumno", nullable = false, unique = true)
    private Alumno alumno;

    @Column(name = "saldo", nullable = false, precision = 10, scale = 2)
    private BigDecimal saldo;

    @Column(name = "limite_diario", nullable = false, precision = 10, scale = 2)
    private BigDecimal limiteDiario;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;
}
