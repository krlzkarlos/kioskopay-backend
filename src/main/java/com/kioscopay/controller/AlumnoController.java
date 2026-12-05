package com.kioscopay.controller;

import com.kioscopay.dto.AlumnoRequest;
import com.kioscopay.dto.AlumnoResponse;
import com.kioscopay.service.AlumnoService;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/** HU03 Registrar hijo (rol PADRE). Respuestas con enlaces HATEOAS. */
@RestController
@RequestMapping("/api/alumnos")
public class AlumnoController {

    private final AlumnoService alumnoService;

    public AlumnoController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    @PostMapping
    public ResponseEntity<EntityModel<AlumnoResponse>> registrar(@Valid @RequestBody AlumnoRequest request, Principal principal) {
        AlumnoResponse alumno = alumnoService.registrar(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(conEnlaces(alumno));
    }

    @GetMapping
    public CollectionModel<EntityModel<AlumnoResponse>> listar(Principal principal) {
        List<EntityModel<AlumnoResponse>> hijos = alumnoService.listarMisHijos(principal.getName()).stream()
                .map(AlumnoController::conEnlaces).toList();
        return CollectionModel.of(hijos, linkTo(AlumnoController.class).withSelfRel());
    }

    @GetMapping("/{idAlumno}")
    public EntityModel<AlumnoResponse> obtener(@PathVariable Long idAlumno, Principal principal) {
        return conEnlaces(alumnoService.obtener(principal.getName(), idAlumno));
    }

    static EntityModel<AlumnoResponse> conEnlaces(AlumnoResponse alumno) {
        EntityModel<AlumnoResponse> modelo = EntityModel.of(alumno,
                linkTo(AlumnoController.class).slash(alumno.idAlumno()).withSelfRel(),
                linkTo(RestriccionController.class, alumno.idAlumno()).withRel("restricciones"));
        if (alumno.idBilletera() != null) {
            modelo.add(linkTo(BilleteraController.class).slash(alumno.idBilletera()).withRel("billetera"));
        }
        return modelo;
    }
}
