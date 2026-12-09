package com.gimnasio.backend.controller;

import java.time.LocalDate;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.gimnasio.backend.model.Asistencia;
import com.gimnasio.backend.service.AsistenciaService;

@RestController
@RequestMapping("/api/asistencias")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
public class AsistenciaController {
    private final AsistenciaService service;
    public AsistenciaController(AsistenciaService service) { this.service = service; }
    public record RegistrarRequest(@NotBlank String socioId, String observacion) {}
    @GetMapping public List<Asistencia> listar(@RequestParam(required = false) LocalDate fecha) { return service.listar(fecha); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Asistencia registrar(@Valid @RequestBody RegistrarRequest request) { return service.registrar(request.socioId(), request.observacion()); }
}
