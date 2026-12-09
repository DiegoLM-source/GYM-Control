package com.gimnasio.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.gimnasio.backend.model.Entrenador;
import com.gimnasio.backend.service.EntrenadorService;

@RestController
@RequestMapping("/api/entrenadores")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
public class EntrenadorController {
    private final EntrenadorService service;
    public EntrenadorController(EntrenadorService service) { this.service = service; }
    @GetMapping public List<Entrenador> listar() { return service.listar(); }
    @PostMapping @PreAuthorize("hasRole('ADMINISTRADOR')") @ResponseStatus(HttpStatus.CREATED) public Entrenador guardar(@Valid @RequestBody Entrenador entrenador) { return service.guardar(entrenador); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')") public Entrenador actualizar(@PathVariable String id, @Valid @RequestBody Entrenador entrenador) { return service.actualizar(id, entrenador); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable String id) { service.eliminar(id); }
}
