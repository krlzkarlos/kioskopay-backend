package com.kioscopay.controller;

import com.kioscopay.dto.LoginRequest;
import com.kioscopay.dto.LoginResponse;
import com.kioscopay.dto.RegistroPadreRequest;
import com.kioscopay.dto.UsuarioResponse;
import com.kioscopay.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** HU01: POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** HU02: POST /api/auth/registro */
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroPadreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarPadre(request));
    }
}
