package com.gimnasio.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.backend.security.UsuarioPrincipal;
import com.gimnasio.backend.service.AuthService;
import com.gimnasio.backend.web.AuthResponse;
import com.gimnasio.backend.web.UsuarioResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record RegistroSocioRequest(
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @NotBlank @Size(max = 40) String documento,
            @NotBlank @Email @Size(max = 254) String correo,
            @Size(max = 40) String telefono,
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record LoginRequest(
            @NotBlank @Email String correo,
            @NotBlank String password) {
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(
            @Valid @RequestBody RegistroSocioRequest request) {
        AuthResponse response = authService.registrarSocio(
                request.nombre(),
                request.apellido(),
                request.documento(),
                request.correo(),
                request.telefono(),
                request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public AuthResponse iniciarSesion(@Valid @RequestBody LoginRequest request) {
        return authService.iniciarSesion(request.correo(), request.password());
    }

    @GetMapping("/me")
    public UsuarioResponse obtenerSesion(
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return authService.obtenerUsuario(principal);
    }

    @PostMapping("/refresh")
    public AuthResponse renovarSesion(
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return authService.renovarSesion(principal);
    }
}
