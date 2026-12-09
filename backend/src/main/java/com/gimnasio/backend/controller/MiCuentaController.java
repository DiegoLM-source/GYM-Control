package com.gimnasio.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.gimnasio.backend.model.Membresia;
import com.gimnasio.backend.model.Pago;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.repository.SocioRepository;
import com.gimnasio.backend.repository.UsuarioRepository;
import com.gimnasio.backend.security.UsuarioPrincipal;
import com.gimnasio.backend.service.MembresiaService;
import com.gimnasio.backend.service.PagoService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/mi-cuenta")
@PreAuthorize("hasRole('SOCIO')")
public class MiCuentaController {

    private final SocioRepository socioRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final MembresiaService membresiaService;
    private final PagoService pagoService;

    public MiCuentaController(
            SocioRepository socioRepository,
            UsuarioRepository usuarioRepository,
            MembresiaService membresiaService,
            PagoService pagoService,
            PasswordEncoder passwordEncoder) {
        this.socioRepository = socioRepository;
        this.usuarioRepository = usuarioRepository;
        this.membresiaService = membresiaService;
        this.pagoService = pagoService;
        this.passwordEncoder = passwordEncoder;
    }

    public record CrearInscripcionRequest(@NotBlank String planId) {
    }

    public record ActualizarPerfilRequest(
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @Size(max = 40) String telefono) {
    }

    public record CambiarPasswordRequest(
            @NotBlank String passwordActual,
            @NotBlank @Size(min = 8, max = 72) String passwordNueva) {
    }

    @GetMapping
    public Socio perfil(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return socioRepository.findById(socioId(principal))
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el perfil del socio."));
    }

    @PutMapping
    public Socio actualizarPerfil(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @Valid @RequestBody ActualizarPerfilRequest request) {
        String id = socioId(principal);
        Socio socio = socioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el perfil del socio."));
        socio.setNombre(request.nombre().trim());
        socio.setApellido(request.apellido().trim());
        socio.setTelefono(request.telefono() == null ? "" : request.telefono().trim());
        socioRepository.save(socio);

        usuarioRepository.findById(principal.id()).ifPresent(usuario -> {
            usuario.setNombre((request.nombre() + " " + request.apellido()).trim());
            usuarioRepository.save(usuario);
        });
        return socio;
    }

    @GetMapping("/membresias")
    public List<Membresia> membresias(
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return membresiaService.obtenerMembresiasPorSocio(socioId(principal));
    }

    @GetMapping("/pagos")
    public List<Pago> pagos(
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return pagoService.obtenerPagosPorSocio(socioId(principal));
    }

    @PostMapping("/inscripciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Membresia inscribirse(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @Valid @RequestBody CrearInscripcionRequest request) {
        return membresiaService.registrarMembresia(
                socioId(principal),
                request.planId());
    }

    @PostMapping("/membresias/{membresiaId}/pago-simulado")
    @ResponseStatus(HttpStatus.CREATED)
    public Pago simularPago(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @PathVariable String membresiaId) {
        return pagoService.registrarPagoSimulado(
                socioId(principal),
                membresiaId);
    }

    @PatchMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @Valid @RequestBody CambiarPasswordRequest request) {
        com.gimnasio.backend.model.Usuario usuario = usuarioRepository.findById(principal.id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "No se encontró la cuenta."));
        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña actual no es correcta.");
        }
        usuario.setPasswordHash(passwordEncoder.encode(request.passwordNueva()));
        usuarioRepository.save(usuario);
    }

    private String socioId(UsuarioPrincipal principal) {
        if (principal.socioId() == null || principal.socioId().isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La cuenta no tiene un perfil de socio asociado.");
        }
        return principal.socioId();
    }
}
