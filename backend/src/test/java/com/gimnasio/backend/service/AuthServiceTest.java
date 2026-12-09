package com.gimnasio.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.gimnasio.backend.model.RolUsuario;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.model.Usuario;
import com.gimnasio.backend.repository.SocioRepository;
import com.gimnasio.backend.repository.UsuarioRepository;
import com.gimnasio.backend.security.JwtTokenService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private SocioRepository socioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenService tokenService;

    @InjectMocks
    private AuthService authService;

    @Test
    void publicRegistrationCreatesOnlyAMemberAccountWithHashedPassword() {
        when(usuarioRepository.existsByCorreoIgnoreCase("socio@example.com"))
                .thenReturn(false);
        when(socioRepository.existsByCorreoIgnoreCase("socio@example.com"))
                .thenReturn(false);
        when(socioRepository.existsByDocumento("12345")).thenReturn(false);
        when(passwordEncoder.encode("strong-password")).thenReturn("bcrypt-hash");
        when(socioRepository.save(any(Socio.class))).thenAnswer(invocation -> {
            Socio socio = invocation.getArgument(0);
            socio.setId("socio-1");
            return socio;
        });
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId("user-1");
            return usuario;
        });
        when(tokenService.crearToken(any(Usuario.class))).thenReturn("signed-token");

        var response = authService.registrarSocio(
                "Ana", "García", "12345", "SOCIO@EXAMPLE.COM",
                "3000000000", "strong-password");

        ArgumentCaptor<Usuario> account = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(account.capture());
        assertEquals("socio@example.com", account.getValue().getCorreo());
        assertEquals(RolUsuario.SOCIO, account.getValue().getRol());
        assertEquals("bcrypt-hash", account.getValue().getPasswordHash());
        assertEquals("socio-1", account.getValue().getSocioId());
        assertEquals("signed-token", response.token());
        assertEquals(RolUsuario.SOCIO, response.usuario().rol());
    }

    @Test
    void fifthFailedLoginBlocksFurtherAttemptsForThatEmail() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("socio@example.com");
        usuario.setPasswordHash("bcrypt-hash");
        when(usuarioRepository.findByCorreoIgnoreCase("socio@example.com"))
                .thenReturn(java.util.Optional.of(usuario));
        when(passwordEncoder.matches("wrong-password", "bcrypt-hash"))
                .thenReturn(false);
        for (int intento = 0; intento < 5; intento++) {
            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.iniciarSesion(
                            "socio@example.com", "wrong-password"));
            assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        }

        ResponseStatusException bloqueo = assertThrows(
                ResponseStatusException.class,
                () -> authService.iniciarSesion(
                        "socio@example.com", "correct-password"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, bloqueo.getStatusCode());
        verify(passwordEncoder, never()).matches("correct-password", "bcrypt-hash");
        verify(usuarioRepository, times(5))
                .findByCorreoIgnoreCase("socio@example.com");
    }

    @Test
    void successfulLoginResetsFailedAttempts() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("socio@example.com");
        usuario.setPasswordHash("bcrypt-hash");
        when(usuarioRepository.findByCorreoIgnoreCase("socio@example.com"))
                .thenReturn(java.util.Optional.of(usuario));
        when(passwordEncoder.matches("wrong-password", "bcrypt-hash"))
                .thenReturn(false);
        when(passwordEncoder.matches("correct-password", "bcrypt-hash"))
                .thenReturn(true);
        when(tokenService.crearToken(usuario)).thenReturn("signed-token");

        for (int intento = 0; intento < 4; intento++) {
            assertThrows(
                    ResponseStatusException.class,
                    () -> authService.iniciarSesion(
                            "socio@example.com", "wrong-password"));
        }
        assertEquals(
                "signed-token",
                authService.iniciarSesion(
                        "socio@example.com", "correct-password").token());

        for (int intento = 0; intento < 5; intento++) {
            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.iniciarSesion(
                            "socio@example.com", "wrong-password"));
            assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        }
    }
}
