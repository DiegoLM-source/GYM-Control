package com.gimnasio.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.backend.model.RolUsuario;
import com.gimnasio.backend.security.UsuarioPrincipal;
import com.gimnasio.backend.service.UsuarioService;
import com.gimnasio.backend.web.UsuarioResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public record CrearCuentaRequest(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank @Email @Size(max = 254) String correo,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotNull RolUsuario rol) {
    }

    public record HabilitarSocioRequest(
            @NotBlank String socioId,
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record CambiarRolRequest(@NotNull RolUsuario rol) {
    }

    public record RestablecerPasswordRequest(
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody CrearCuentaRequest request) {
        return usuarioService.crearCuentaInterna(
                request.nombre(),
                request.correo(),
                request.password(),
                request.rol());
    }

    @PostMapping("/socios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse habilitarSocio(
            @Valid @RequestBody HabilitarSocioRequest request) {
        return usuarioService.habilitarCuentaSocio(
                request.socioId(),
                request.password());
    }

    @PatchMapping("/{id}/estado")
    public UsuarioResponse cambiarEstado(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable String id,
            @RequestParam boolean activo) {
        return usuarioService.cambiarEstado(id, activo, principal.id());
    }

    @PatchMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody CambiarRolRequest request) {
        return usuarioService.cambiarRol(id, request.rol(), principal.id());
    }

    @PatchMapping("/{id}/password")
    public UsuarioResponse restablecerPassword(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody RestablecerPasswordRequest request) {
        return usuarioService.restablecerPassword(id, request.password(), principal.id());
    }
}
