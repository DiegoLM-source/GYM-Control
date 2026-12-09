
package com.gimnasio.backend.controller;

import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.service.SocioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/socios")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
public class SocioController {

    private final SocioService socioService;

    public SocioController(SocioService socioService) {
        this.socioService = socioService;
    }

    @GetMapping
    public ResponseEntity<List<Socio>> listarSocios() {
        return ResponseEntity.ok(socioService.listarSocios());
    }

    // GET: consultar un socio por ID
    @GetMapping("/{id}")
    public ResponseEntity<Socio> buscarPorId(@PathVariable String id) {
        return ResponseEntity.ok(socioService.buscarPorId(id));
    }

    // POST: registrar un socio
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Socio> guardarSocio(
            @Valid @RequestBody Socio socio) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(socioService.guardarSocio(socio));
    }

    // PUT: actualizar un socio
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Socio> actualizarSocio(
            @PathVariable String id,
            @Valid @RequestBody Socio socio) {
        return ResponseEntity.ok(
                socioService.actualizarSocio(id, socio)
        );
    }

    // DELETE: eliminar un socio
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminarSocio(@PathVariable String id) {
        socioService.eliminarSocio(id);
        return ResponseEntity.noContent().build();
    }
}
