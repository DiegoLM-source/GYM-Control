package com.gimnasio.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.model.Usuario;
import com.gimnasio.backend.repository.SocioRepository;
import com.gimnasio.backend.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private SocioRepository socioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void cannotEnableSecondAccountForTheSameMember() {
        Socio socio = new Socio("Ana", "García", "12345", "ana@example.com", "3000000000");
        socio.setId("socio-1");
        when(socioRepository.findById("socio-1")).thenReturn(Optional.of(socio));
        when(usuarioRepository.findBySocioId("socio-1"))
                .thenReturn(Optional.of(new Usuario()));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.habilitarCuentaSocio("socio-1", "secure-pass-123"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
}
