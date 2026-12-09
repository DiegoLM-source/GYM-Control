package com.gimnasio.backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.gimnasio.backend.model.Membresia;
import com.gimnasio.backend.model.Plan;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.repository.MembresiaRepository;
import com.gimnasio.backend.repository.PlanRepository;
import com.gimnasio.backend.repository.SocioRepository;

@Service
public class MembresiaService {

    private final MembresiaRepository membresiaRepository;
    private final SocioRepository socioRepository;
    private final PlanRepository planRepository;

    public MembresiaService(
            MembresiaRepository membresiaRepository,
            SocioRepository socioRepository,
            PlanRepository planRepository) {

        this.membresiaRepository = membresiaRepository;
        this.socioRepository = socioRepository;
        this.planRepository = planRepository;
    }

    public List<Membresia> obtenerMembresias() {
        actualizarMembresiasVencidas();
        return membresiaRepository.findAll();
    }

    public List<Membresia> obtenerMembresiasPorSocio(String socioId) {
        actualizarMembresiasVencidas();

        if (!socioRepository.existsById(socioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El socio no existe."
            );
        }

        return membresiaRepository.findBySocioId(socioId);
    }

    public Membresia obtenerMembresia(String id) {
        actualizarMembresiasVencidas();

        return membresiaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "La membresía no existe."
                ));
    }

    public Membresia registrarMembresia(String socioId, String planId) {

        actualizarMembresiasVencidas();

        if (socioId == null || socioId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del socio es obligatorio."
            );
        }

        if (planId == null || planId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del plan es obligatorio."
            );
        }

        Socio socio = socioRepository.findById(socioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El socio no existe."
                ));

        if (!"ACTIVO".equalsIgnoreCase(socio.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede asignar una membresía a un socio inactivo."
            );
        }

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El plan no existe."
                ));

        if (!plan.isActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede contratar un plan inactivo."
            );
        }

        boolean tieneMembresiaActiva =
                membresiaRepository.existsBySocioIdAndEstado(
                        socioId,
                        "ACTIVA"
                );

        boolean tienePagoPendiente =
                membresiaRepository.existsBySocioIdAndEstado(
                        socioId,
                        "PENDIENTE_PAGO"
                );

        if (tieneMembresiaActiva || tienePagoPendiente) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El socio ya tiene una membresía activa o pendiente de pago."
            );
        }

        if (plan.getDuracionDias() <= 0 ||
                !Double.isFinite(plan.getPrecio()) ||
                plan.getPrecio() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El plan tiene una duración o precio inválido."
            );
        }

        Membresia membresia = new Membresia();

        membresia.setSocioId(socio.getId());
        membresia.setNombreSocio(
                socio.getNombre() + " " + socio.getApellido()
        );
        membresia.setDocumentoSocio(socio.getDocumento());

        membresia.setPlanId(plan.getId());
        membresia.setNombrePlan(plan.getNombre());

        membresia.setDuracionDiasContratada(plan.getDuracionDias());

        membresia.setPrecioContratado(
                BigDecimal.valueOf(plan.getPrecio())
        );

        membresia.setEstado("PENDIENTE_PAGO");

        return membresiaRepository.save(membresia);
    }

    public Membresia activarTrasPago(String membresiaId, LocalDate fechaPago) {
        Membresia membresia = obtenerMembresia(membresiaId);
        if (!"PENDIENTE_PAGO".equals(membresia.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La membresía no está pendiente de pago.");
        }

        LocalDate fechaInicio = fechaPago;
        membresia.setFechaInicio(fechaInicio);
        membresia.setFechaVencimiento(
                fechaInicio.plusDays(membresia.getDuracionDiasContratada() - 1L));
        membresia.setEstado("ACTIVA");
        return membresiaRepository.save(membresia);
    }

    public Membresia cancelarMembresia(String id) {

        Membresia membresia = obtenerMembresia(id);

        if ("VENCIDA".equals(membresia.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede cancelar una membresía que ya está vencida."
            );
        }

        if ("CANCELADA".equals(membresia.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La membresía ya está cancelada."
            );
        }

        membresia.setEstado("CANCELADA");

        return membresiaRepository.save(membresia);
    }

    public void actualizarMembresiasVencidas() {

        LocalDate hoy = LocalDate.now();

        List<Membresia> activas =
                membresiaRepository.findByEstado("ACTIVA");

        for (Membresia membresia : activas) {

            if (membresia.getFechaVencimiento() != null &&
                    hoy.isAfter(membresia.getFechaVencimiento())) {

                membresia.setEstado("VENCIDA");

                membresiaRepository.save(membresia);
            }
        }
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void ejecutarVencimientosAutomaticos() {
        actualizarMembresiasVencidas();
    }
}
