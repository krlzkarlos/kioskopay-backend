package com.kioscopay.service;

import com.kioscopay.dto.LoginRequest;
import com.kioscopay.dto.LoginResponse;
import com.kioscopay.dto.RegistroPadreRequest;
import com.kioscopay.dto.UsuarioResponse;
import com.kioscopay.entity.Rol;
import com.kioscopay.entity.Usuario;
import com.kioscopay.exception.AccesoDenegadoException;
import com.kioscopay.exception.CredencialesInvalidasException;
import com.kioscopay.exception.RecursoDuplicadoException;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.repository.RolRepository;
import com.kioscopay.repository.UsuarioRepository;
import com.kioscopay.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/** HU01 Iniciar sesión, HU02 Registrar cuenta de padre. */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    static final String CREDENCIALES_INVALIDAS = "Credenciales inválidas";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Clock clock;

    public AuthService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.clock = clock;
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException(CREDENCIALES_INVALIDAS));
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException(CREDENCIALES_INVALIDAS);
        }
        if (!usuario.isActivo()) {
            throw new AccesoDenegadoException("El usuario está inactivo");
        }
        String rol = usuario.getRol().getNombre();
        String token = jwtService.generarToken(usuario.getCorreo(), rol);
        log.info("Inicio de sesión: {} ({})", usuario.getCorreo(), rol);
        return LoginResponse.bearer(token, rol, usuario.getNombres(), usuario.getCorreo());
    }

    @Transactional
    public UsuarioResponse registrarPadre(RegistroPadreRequest request) {
        String correo = request.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new RecursoDuplicadoException("El correo ya está registrado");
        }
        if (usuarioRepository.existsByDni(request.dni())) {
            throw new RecursoDuplicadoException("El DNI ya está registrado");
        }
        Rol rolPadre = rolRepository.findByNombre(Rol.PADRE)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol PADRE"));

        Usuario usuario = new Usuario();
        usuario.setRol(rolPadre);
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setDni(request.dni());
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setActivo(true);
        usuario.setFechaRegistro(LocalDateTime.now(clock));

        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Padre registrado: {}", guardado.getCorreo());
        return UsuarioResponse.from(guardado);
    }
}
