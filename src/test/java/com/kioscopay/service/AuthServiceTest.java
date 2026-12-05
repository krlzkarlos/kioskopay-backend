package com.kioscopay.service;

import com.kioscopay.TestData;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** CP01, CP02, CP03: HU01 y HU02. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;

    private AuthService authService;
    private Usuario padre;

    @BeforeEach
    void setUp() {
        authService = new AuthService(usuarioRepository, rolRepository, passwordEncoder, jwtService, TestData.CLOCK);
        padre = TestData.usuario(1L, "padre@correo.com", Rol.PADRE);
    }

    @Test
    void loginConCredencialesValidasDevuelveToken() {
        when(usuarioRepository.findByCorreo("padre@correo.com")).thenReturn(Optional.of(padre));
        when(passwordEncoder.matches("Clave12345", "hash")).thenReturn(true);
        when(jwtService.generarToken("padre@correo.com", Rol.PADRE)).thenReturn("token-jwt");

        LoginResponse respuesta = authService.login(new LoginRequest("padre@correo.com", "Clave12345"));

        assertThat(respuesta.token()).isEqualTo("token-jwt");
        assertThat(respuesta.tipo()).isEqualTo("Bearer");
        assertThat(respuesta.rol()).isEqualTo(Rol.PADRE);
    }

    @Test
    void loginConCorreoInexistenteLanzaCredencialesInvalidas() {
        when(usuarioRepository.findByCorreo("nadie@correo.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("nadie@correo.com", "x")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Credenciales inválidas");
    }

    @Test
    void loginConContrasenaIncorrectaLanzaCredencialesInvalidas() {
        when(usuarioRepository.findByCorreo("padre@correo.com")).thenReturn(Optional.of(padre));
        when(passwordEncoder.matches("mala", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("padre@correo.com", "mala")))
                .isInstanceOf(CredencialesInvalidasException.class);
        verifyNoInteractions(jwtService);
    }

    @Test
    void loginDeUsuarioInactivoLanzaAccesoDenegado() {
        padre.setActivo(false);
        when(usuarioRepository.findByCorreo("padre@correo.com")).thenReturn(Optional.of(padre));
        when(passwordEncoder.matches("Clave12345", "hash")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(new LoginRequest("padre@correo.com", "Clave12345")))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void registrarPadreCreaUsuarioConRolPadre() {
        RegistroPadreRequest request = new RegistroPadreRequest("Juan", "Pérez", "12345678", "Juan@Correo.com", "Clave12345");
        when(usuarioRepository.existsByCorreo("juan@correo.com")).thenReturn(false);
        when(usuarioRepository.existsByDni("12345678")).thenReturn(false);
        when(rolRepository.findByNombre(Rol.PADRE)).thenReturn(Optional.of(TestData.rol(Rol.PADRE)));
        when(passwordEncoder.encode("Clave12345")).thenReturn("hash-nuevo");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setIdUsuario(10L);
            return u;
        });

        UsuarioResponse respuesta = authService.registrarPadre(request);

        assertThat(respuesta.idUsuario()).isEqualTo(10L);
        assertThat(respuesta.correo()).isEqualTo("juan@correo.com");
        assertThat(respuesta.rol()).isEqualTo(Rol.PADRE);
    }

    @Test
    void registrarConCorreoExistenteLanzaDuplicado() {
        when(usuarioRepository.existsByCorreo("padre@correo.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrarPadre(
                new RegistroPadreRequest("Juan", "Pérez", "12345678", "padre@correo.com", "Clave12345")))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessage("El correo ya está registrado");
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrarConDniExistenteLanzaDuplicado() {
        when(usuarioRepository.existsByCorreo("nuevo@correo.com")).thenReturn(false);
        when(usuarioRepository.existsByDni("12345678")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrarPadre(
                new RegistroPadreRequest("Juan", "Pérez", "12345678", "nuevo@correo.com", "Clave12345")))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessage("El DNI ya está registrado");
    }

    @Test
    void registrarSinRolPadreLanzaNoEncontrado() {
        when(usuarioRepository.existsByCorreo("nuevo@correo.com")).thenReturn(false);
        when(usuarioRepository.existsByDni("12345678")).thenReturn(false);
        when(rolRepository.findByNombre(Rol.PADRE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.registrarPadre(
                new RegistroPadreRequest("Juan", "Pérez", "12345678", "nuevo@correo.com", "Clave12345")))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
