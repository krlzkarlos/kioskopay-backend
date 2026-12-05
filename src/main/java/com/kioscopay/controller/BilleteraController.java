package com.kioscopay.controller;

import com.kioscopay.dto.BilleteraResponse;
import com.kioscopay.dto.LimiteRequest;
import com.kioscopay.dto.MovimientoResponse;
import com.kioscopay.dto.RecargaRequest;
import com.kioscopay.service.BilleteraService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/** HU07 Recargar saldo, HU08 Saldo y movimientos, HU09 Límite diario (rol PADRE). */
@RestController
@RequestMapping("/api/billeteras")
public class BilleteraController {

    private final BilleteraService billeteraService;

    public BilleteraController(BilleteraService billeteraService) {
        this.billeteraService = billeteraService;
    }

    @GetMapping("/{idBilletera}")
    public ResponseEntity<EntityModel<BilleteraResponse>> obtener(@PathVariable Long idBilletera, Principal principal) {
        return sinCache(conEnlaces(billeteraService.obtener(principal.getName(), idBilletera)));
    }

    @PostMapping("/{idBilletera}/recargas")
    public ResponseEntity<EntityModel<BilleteraResponse>> recargar(@PathVariable Long idBilletera,
                                                                   @Valid @RequestBody RecargaRequest request,
                                                                   Principal principal) {
        return sinCache(conEnlaces(billeteraService.recargar(principal.getName(), idBilletera, request)));
    }

    @GetMapping("/{idBilletera}/movimientos")
    public ResponseEntity<Page<MovimientoResponse>> movimientos(@PathVariable Long idBilletera,
                                                                @PageableDefault(size = 10) Pageable pageable,
                                                                Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(billeteraService.movimientos(principal.getName(), idBilletera, pageable));
    }

    @PutMapping("/{idBilletera}/limite")
    public ResponseEntity<EntityModel<BilleteraResponse>> actualizarLimite(@PathVariable Long idBilletera,
                                                                           @Valid @RequestBody LimiteRequest request,
                                                                           Principal principal) {
        return sinCache(conEnlaces(billeteraService.actualizarLimite(principal.getName(), idBilletera, request)));
    }

    private static EntityModel<BilleteraResponse> conEnlaces(BilleteraResponse b) {
        return EntityModel.of(b,
                linkTo(BilleteraController.class).slash(b.idBilletera()).withSelfRel(),
                linkTo(BilleteraController.class).slash(b.idBilletera()).slash("movimientos").withRel("movimientos"),
                linkTo(BilleteraController.class).slash(b.idBilletera()).slash("recargas").withRel("recargar"),
                linkTo(BilleteraController.class).slash(b.idBilletera()).slash("limite").withRel("limite"),
                linkTo(AlumnoController.class).slash(b.idAlumno()).withRel("alumno"));
    }

    /** Restricción REST "cacheable": los datos de saldo nunca se guardan en caché. */
    private static <T> ResponseEntity<T> sinCache(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }
}
