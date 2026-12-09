package com.gimnasio.backend.controller;

import com.gimnasio.backend.model.Plan;
import com.gimnasio.backend.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planes")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'TRABAJADOR')")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public List<Plan> obtenerPlanes() {
        return planService.obtenerPlanes();
    }

    @GetMapping("/activos")
    @PreAuthorize("permitAll()")
    public List<Plan> obtenerPlanesActivos() {
        return planService.obtenerPlanesActivos();
    }

    @GetMapping("/{id}")
    public Plan obtenerPlan(@PathVariable String id) {
        return planService.obtenerPlan(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Plan registrarPlan(@Valid @RequestBody Plan plan) {
        return planService.registrarPlan(plan);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Plan actualizarPlan(
            @PathVariable String id,
            @Valid @RequestBody Plan plan) {
        return planService.actualizarPlan(id, plan);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Plan cambiarEstado(
            @PathVariable String id,
            @RequestParam boolean activo) {
        return planService.cambiarEstado(id, activo);
    }
}
