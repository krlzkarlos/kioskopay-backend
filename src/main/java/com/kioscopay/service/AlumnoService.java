package com.kioscopay.service;

import com.kioscopay.dto.AlumnoRequest;
import com.kioscopay.dto.AlumnoResponse;
import com.kioscopay.entity.Alumno;
import com.kioscopay.entity.Billetera;
import com.kioscopay.entity.Usuario;
import com.kioscopay.exception.AccesoDenegadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.AlumnoRepository;
import com.kioscopay.repository.BilleteraRepository;
import com.kioscopay.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** HU03 Registrar hijo. También valida que un alumno pertenezca al padre autenticado. */
@Service
@Transactional(readOnly = true)
public class AlumnoService {

    private static final Logger log = LoggerFactory.getLogger(AlumnoService.class);
    static final BigDecimal LIMITE_POR_DEFECTO = new BigDecimal("10.00");

    private final AlumnoRepository alumnoRepository;
    private final BilleteraRepository billeteraRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    public AlumnoService(AlumnoRepository alumnoRepository, BilleteraRepository billeteraRepository,
                         UsuarioRepository usuarioRepository, Clock clock) {
        this.alumnoRepository = alumnoRepository;
        this.billeteraRepository = billeteraRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    @Transactional
    public AlumnoResponse registrar(String correoPadre, AlumnoRequest request) {
        Usuario padre = buscarUsuario(correoPadre);

        Alumno alumno = new Alumno();
        alumno.setPadre(padre);
        alumno.setCodigoAlumno(generarCodigo());
        alumno.setNombres(request.nombres().trim());
        alumno.setApellidos(request.apellidos().trim());
        alumno.setGrado(request.grado().trim());
        alumno.setSeccion(request.seccion().toUpperCase(Locale.ROOT));
        alumno.setActivo(true);
        Alumno guardado = alumnoRepository.save(alumno);

        Billetera billetera = new Billetera();
        billetera.setAlumno(guardado);
        billetera.setSaldo(new BigDecimal("0.00"));
        billetera.setLimiteDiario(LIMITE_POR_DEFECTO);
        billetera.setFechaActualizacion(LocalDateTime.now(clock));
        Billetera billeteraGuardada = billeteraRepository.save(billetera);

        log.info("Alumno {} registrado por {}", guardado.getCodigoAlumno(), correoPadre);
        return AlumnoResponse.from(guardado, billeteraGuardada);
    }

    public List<AlumnoResponse> listarMisHijos(String correoPadre) {
        Usuario padre = buscarUsuario(correoPadre);
        return alumnoRepository.findByPadreIdUsuario(padre.getIdUsuario()).stream()
                .map(a -> AlumnoResponse.from(a, billeteraRepository.findByAlumnoIdAlumno(a.getIdAlumno()).orElse(null)))
                .toList();
    }

    public AlumnoResponse obtener(String correoPadre, Long idAlumno) {
        Alumno alumno = buscarHijo(correoPadre, idAlumno);
        return AlumnoResponse.from(alumno, billeteraRepository.findByAlumnoIdAlumno(idAlumno).orElse(null));
    }

    /** Devuelve el alumno solo si pertenece al padre autenticado; si no, 403. */
    public Alumno buscarHijo(String correoPadre, Long idAlumno) {
        Alumno alumno = alumnoRepository.findById(idAlumno)
                .orElseThrow(() -> new RecursoNoEncontradoException("Alumno no encontrado"));
        if (!alumno.getPadre().getCorreo().equalsIgnoreCase(correoPadre)) {
            throw new AccesoDenegadoException("El alumno no pertenece al usuario autenticado");
        }
        return alumno;
    }

    /** Código único con formato AL-AAAA-NNNN. */
    String generarCodigo() {
        int anio = LocalDate.now(clock).getYear();
        long correlativo = alumnoRepository.count() + 1;
        String codigo = String.format("AL-%d-%04d", anio, correlativo);
        while (alumnoRepository.existsByCodigoAlumno(codigo)) {
            correlativo++;
            codigo = String.format("AL-%d-%04d", anio, correlativo);
        }
        return codigo;
    }

    private Usuario buscarUsuario(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}
