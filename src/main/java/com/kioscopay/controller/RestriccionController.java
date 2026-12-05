package com.kioscopay.controller;

import com.kioscopay.dto.RestriccionRequest;
import com.kioscopay.dto.RestriccionResponse;
import com.kioscopay.service.RestriccionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/** HU06 Restringir productos o categorías a un hijo (rol PADRE). */
@RestController
@RequestMapping("/api/alumnos/{idAlumno}/restricciones")
public class RestriccionController {

    private final RestriccionService restriccionService;

    public RestriccionController(RestriccionService restriccionService) {
        this.restriccionService = restriccionService;
    }

    @GetMapping
    public List<RestriccionResponse> listar(@PathVariable Long idAlumno, Principal principal) {
        return restriccionService.listar(principal.getName(), idAlumno);
    }

    @PostMapping
    public ResponseEntity<RestriccionResponse> crear(@PathVariable Long idAlumno, @RequestBody RestriccionRequest request,
                                                     Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restriccionService.crear(principal.getName(), idAlumno, request));
    }

    @DeleteMapping("/{idRestriccion}")
    public ResponseEntity<Void> eliminar(@PathVariable Long idAlumno, @PathVariable Long idRestriccion, Principal principal) {
        restriccionService.eliminar(principal.getName(), idAlumno, idRestriccion);
        return ResponseEntity.noContent().build();
    }
}
