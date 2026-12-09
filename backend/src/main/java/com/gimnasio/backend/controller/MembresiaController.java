package com.gimnasio.backend.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.gimnasio.backend.model.Membresia;
import com.gimnasio.backend.service.MembresiaService;

@RestController
@RequestMapping("/api/membresias")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
public class MembresiaController {

    private final MembresiaService membresiaService;

    public MembresiaController(MembresiaService membresiaService) {
        this.membresiaService = membresiaService;
    }

    public record CrearMembresiaRequest(
            @NotBlank(message = "El socio es obligatorio")
            String socioId,

            @NotBlank(message = "El plan es obligatorio")
            String planId
    ) {
    }

    @GetMapping
    public List<Membresia> obtenerMembresias() {
        return membresiaService.obtenerMembresias();
    }

    @GetMapping("/socio/{socioId}")
    public List<Membresia> obtenerMembresiasPorSocio(
            @PathVariable String socioId) {

        return membresiaService.obtenerMembresiasPorSocio(socioId);
    }

    @GetMapping("/{id}")
    public Membresia obtenerMembresia(@PathVariable String id) {
        return membresiaService.obtenerMembresia(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public Membresia registrarMembresia(
            @Valid @RequestBody CrearMembresiaRequest request) {

        return membresiaService.registrarMembresia(
                request.socioId(),
                request.planId()
        );
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Membresia cancelarMembresia(@PathVariable String id) {
        return membresiaService.cancelarMembresia(id);
    }
}
