package com.gimnasio.backend.service;

import com.gimnasio.backend.model.Plan;
import com.gimnasio.backend.repository.PlanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    public List<Plan> obtenerPlanes() {
        return planRepository.findAll();
    }

    public List<Plan> obtenerPlanesActivos() {
        return planRepository.findByActivoTrue();
    }

    public Plan obtenerPlan(String id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan no encontrado"));
    }

    public Plan registrarPlan(Plan plan) {

        validarPlan(plan);

        if (planRepository.existsByNombreIgnoreCase(plan.getNombre().trim())) {
            throw new RuntimeException("Ya existe un plan con ese nombre");
        }

        plan.setNombre(plan.getNombre().trim());
        plan.setActivo(true);

        return planRepository.save(plan);
    }

    public Plan actualizarPlan(String id, Plan datos) {

        Plan plan = obtenerPlan(id);

        validarPlan(datos);

        String nombre = datos.getNombre().trim();

        if (planRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new RuntimeException("Ya existe otro plan con ese nombre");
        }

        plan.setNombre(nombre);
        plan.setDuracionDias(datos.getDuracionDias());

        if (Double.compare(plan.getPrecio(), datos.getPrecio()) != 0) {

            Plan.CambioPrecio cambio = new Plan.CambioPrecio(
                    plan.getPrecio(),
                    datos.getPrecio()
            );

            plan.getHistorialPrecios().add(cambio);
            plan.setPrecio(datos.getPrecio());
        }

        return planRepository.save(plan);
    }

    public Plan cambiarEstado(String id, boolean activo) {

        Plan plan = obtenerPlan(id);

        plan.setActivo(activo);

        return planRepository.save(plan);
    }

    private void validarPlan(Plan plan) {

        if (plan.getNombre() == null || plan.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre del plan es obligatorio");
        }

        if (plan.getDuracionDias() <= 0) {
            throw new RuntimeException("La duración debe ser mayor a cero");
        }

        if (!Double.isFinite(plan.getPrecio()) || plan.getPrecio() <= 0) {
            throw new RuntimeException("El precio debe ser mayor a cero");
        }
    }
}
