package com.kioscopay.controller;

import com.kioscopay.dto.ProductoRequest;
import com.kioscopay.dto.ProductoResponse;
import com.kioscopay.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

/** HU05 Gestionar productos (GET: todos los roles; escritura: CAJERO o ADMIN). */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public ResponseEntity<Page<ProductoResponse>> buscar(@RequestParam(required = false) String nombre,
                                                         @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES))
                .body(productoService.buscar(nombre, pageable));
    }

    @GetMapping("/{idProducto}")
    public ProductoResponse obtener(@PathVariable Long idProducto) {
        return productoService.obtener(idProducto);
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{idProducto}")
    public ProductoResponse actualizar(@PathVariable Long idProducto, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(idProducto, request);
    }

    @DeleteMapping("/{idProducto}")
    public ResponseEntity<Void> desactivar(@PathVariable Long idProducto) {
        productoService.desactivar(idProducto);
        return ResponseEntity.noContent().build();
    }
}
