package com.kioscopay.controller;

import com.kioscopay.dto.VentaRequest;
import com.kioscopay.dto.VentaResponse;
import com.kioscopay.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/** HU10 Registrar venta, HU11 Anular venta (rol CAJERO). */
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @PostMapping
    public ResponseEntity<EntityModel<VentaResponse>> registrar(@Valid @RequestBody VentaRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(conEnlaces(ventaService.registrar(principal.getName(), request)));
    }

    @GetMapping("/{idVenta}")
    public EntityModel<VentaResponse> obtener(@PathVariable Long idVenta) {
        return conEnlaces(ventaService.obtener(idVenta));
    }

    @PatchMapping("/{idVenta}/anular")
    public EntityModel<VentaResponse> anular(@PathVariable Long idVenta, Principal principal) {
        return conEnlaces(ventaService.anular(idVenta, principal.getName()));
    }

    /** HATEOAS: el enlace "anular" solo aparece si la venta está PAGADA. */
    static EntityModel<VentaResponse> conEnlaces(VentaResponse venta) {
        EntityModel<VentaResponse> modelo = EntityModel.of(venta,
                linkTo(VentaController.class).slash(venta.idVenta()).withSelfRel());
        if ("PAGADA".equals(venta.estado())) {
            modelo.add(linkTo(VentaController.class).slash(venta.idVenta()).slash("anular").withRel("anular"));
        }
        return modelo;
    }
}
