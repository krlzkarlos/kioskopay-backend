package com.kioscopay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "alumno")
@Getter
@Setter
@NoArgsConstructor
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alumno")
    private Long idAlumno;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_padre", nullable = false)
    private Usuario padre;

    @Column(name = "codigo_alumno", nullable = false, unique = true, length = 12)
    private String codigoAlumno;

    @Column(name = "nombres", nullable = false, length = 80)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 80)
    private String apellidos;

    @Column(name = "grado", nullable = false, length = 20)
    private String grado;

    @Column(name = "seccion", nullable = false, length = 1)
    private String seccion;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
}
