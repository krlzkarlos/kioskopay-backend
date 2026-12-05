package com.kioscopay.service;

import com.kioscopay.dto.RestriccionRequest;
import com.kioscopay.dto.RestriccionResponse;
import com.kioscopay.entity.Alumno;
import com.kioscopay.entity.Restriccion;
import com.kioscopay.exception.AccesoDenegadoException;
import com.kioscopay.exception.RecursoDuplicadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.exception.SolicitudInvalidaException;
import com.kioscopay.repository.CategoriaRepository;
import com.kioscopay.repository.ProductoRepository;
import com.kioscopay.repository.RestriccionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** HU06 Restringir productos o categorías a un hijo. */
@Service
@Transactional(readOnly = true)
public class RestriccionService {

    private static final Logger log = LoggerFactory.getLogger(RestriccionService.class);

    private final RestriccionRepository restriccionRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final AlumnoService alumnoService;
    private final Clock clock;

    public RestriccionService(RestriccionRepository restriccionRepository, ProductoRepository productoRepository,
                              CategoriaRepository categoriaRepository, AlumnoService alumnoService, Clock clock) {
        this.restriccionRepository = restriccionRepository;
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.alumnoService = alumnoService;
        this.clock = clock;
    }

    public List<RestriccionResponse> listar(String correoPadre, Long idAlumno) {
        alumnoService.buscarHijo(correoPadre, idAlumno);
        return restriccionRepository.findByAlumnoIdAlumno(idAlumno).stream().map(RestriccionResponse::from).toList();
    }

    @Transactional
    public RestriccionResponse crear(String correoPadre, Long idAlumno, RestriccionRequest request) {
        Alumno alumno = alumnoService.buscarHijo(correoPadre, idAlumno);
        boolean porProducto = request.idProducto() != null;
        boolean porCategoria = request.idCategoria() != null;
        if (porProducto == porCategoria) {
            throw new SolicitudInvalidaException("Indique solo un producto o solo una categoría");
        }

        Restriccion restriccion = new Restriccion();
        restriccion.setAlumno(alumno);
        restriccion.setFechaRegistro(LocalDateTime.now(clock));
        if (porProducto) {
            if (restriccionRepository.existsByAlumnoIdAlumnoAndProductoIdProducto(idAlumno, request.idProducto())) {
                throw new RecursoDuplicadoException("La restricción ya existe");
            }
            restriccion.setProducto(productoRepository.findById(request.idProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado")));
        } else {
            if (restriccionRepository.existsByAlumnoIdAlumnoAndCategoriaIdCategoria(idAlumno, request.idCategoria())) {
                throw new RecursoDuplicadoException("La restricción ya existe");
            }
            restriccion.setCategoria(categoriaRepository.findById(request.idCategoria())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada")));
        }
        Restriccion guardada = restriccionRepository.save(restriccion);
        log.info("Restricción {} registrada para el alumno {}", guardada.getIdRestriccion(), alumno.getCodigoAlumno());
        return RestriccionResponse.from(guardada);
    }

    @Transactional
    public void eliminar(String correoPadre, Long idAlumno, Long idRestriccion) {
        alumnoService.buscarHijo(correoPadre, idAlumno);
        Restriccion restriccion = restriccionRepository.findById(idRestriccion)
                .orElseThrow(() -> new RecursoNoEncontradoException("Restricción no encontrada"));
        if (!restriccion.getAlumno().getIdAlumno().equals(idAlumno)) {
            throw new AccesoDenegadoException("La restricción no pertenece al alumno indicado");
        }
        restriccionRepository.delete(restriccion);
    }
}
