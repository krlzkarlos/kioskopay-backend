package com.kioscopay.controller;

import com.kioscopay.dto.CategoriaRequest;
import com.kioscopay.dto.CategoriaResponse;
import com.kioscopay.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

/** HU04 Gestionar categorías (GET: todos los roles; escritura: CAJERO o ADMIN). */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES))
                .body(categoriaService.listarActivas());
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(request));
    }

    @PutMapping("/{idCategoria}")
    public CategoriaResponse actualizar(@PathVariable Integer idCategoria, @Valid @RequestBody CategoriaRequest request) {
        return categoriaService.actualizar(idCategoria, request);
    }

    @DeleteMapping("/{idCategoria}")
    public ResponseEntity<Void> desactivar(@PathVariable Integer idCategoria) {
        categoriaService.desactivar(idCategoria);
        return ResponseEntity.noContent().build();
    }
}
