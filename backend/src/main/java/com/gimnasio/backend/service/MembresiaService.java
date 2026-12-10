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
        boolean tieneRenovacionProgramada =
                membresiaRepository.existsBySocioIdAndEstado(
                        socioId,
                        "PROGRAMADA"
                );

        if (tieneMembresiaActiva || tienePagoPendiente || tieneRenovacionProgramada) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El socio ya tiene una membresía activa, programada o pendiente de pago."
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

    public Membresia renovarMembresia(String socioId, String membresiaId, String planId) {
        actualizarMembresiasVencidas();

        Membresia anterior = membresiaRepository.findById(membresiaId)
                .filter(membresia -> socioId.equals(membresia.getSocioId()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la membresía."
                ));

        if (!List.of("ACTIVA", "VENCIDA", "CANCELADA").contains(anterior.getEstado())
                || anterior.getFechaInicio() == null
                || anterior.getFechaVencimiento() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo puedes renovar una membresía que ya fue activada."
            );
        }

        boolean tienePagoPendiente =
                membresiaRepository.existsBySocioIdAndEstado(socioId, "PENDIENTE_PAGO");
        boolean tieneRenovacionProgramada =
                membresiaRepository.existsBySocioIdAndEstado(socioId, "PROGRAMADA");
        if (tienePagoPendiente || tieneRenovacionProgramada) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya tienes una renovación pendiente o programada."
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
                    "No se puede renovar para un socio inactivo."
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
        if (plan.getDuracionDias() <= 0
                || !Double.isFinite(plan.getPrecio())
                || plan.getPrecio() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El plan tiene una duración o precio inválido."
            );
        }

        Membresia renovacion = new Membresia();
        renovacion.setSocioId(socio.getId());
        renovacion.setNombreSocio(socio.getNombre() + " " + socio.getApellido());
        renovacion.setDocumentoSocio(socio.getDocumento());
        renovacion.setPlanId(plan.getId());
        renovacion.setNombrePlan(plan.getNombre());
        renovacion.setDuracionDiasContratada(plan.getDuracionDias());
        renovacion.setPrecioContratado(BigDecimal.valueOf(plan.getPrecio()));
        renovacion.setRenovacionDeMembresiaId(anterior.getId());
        renovacion.setEstado("PENDIENTE_PAGO");
        return membresiaRepository.save(renovacion);
    }

    public Membresia activarTrasPago(String membresiaId, LocalDate fechaPago) {
        Membresia membresia = obtenerMembresia(membresiaId);
        if (!"PENDIENTE_PAGO".equals(membresia.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La membresía no está pendiente de pago.");
        }

        LocalDate fechaInicio = fechaPago;
        if (membresia.getRenovacionDeMembresiaId() != null) {
            Membresia anterior = membresiaRepository
                    .findById(membresia.getRenovacionDeMembresiaId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "No se encontró la membresía que se intenta renovar."
                    ));
            if ("ACTIVA".equals(anterior.getEstado())
                    && anterior.getFechaVencimiento() != null
                    && !anterior.getFechaVencimiento().isBefore(fechaPago)) {
                fechaInicio = anterior.getFechaVencimiento().plusDays(1);
            }
        }
        membresia.setFechaInicio(fechaInicio);
        membresia.setFechaVencimiento(
                fechaInicio.plusDays(membresia.getDuracionDiasContratada() - 1L));
        membresia.setEstado(fechaInicio.isAfter(fechaPago) ? "PROGRAMADA" : "ACTIVA");
        return membresiaRepository.save(membresia);
    }

    public Membresia cancelarMembresiaSocio(String socioId, String membresiaId) {
        Membresia membresia = membresiaRepository.findById(membresiaId)
                .filter(registro -> socioId.equals(registro.getSocioId()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la membresía."
                ));

        return cancelarMembresia(membresiaId);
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

        if ("ACTIVA".equals(membresia.getEstado())) {
            boolean tieneRenovacionVigente = membresiaRepository
                    .findByRenovacionDeMembresiaId(id)
                    .stream()
                    .anyMatch(renovacion -> List.of("PENDIENTE_PAGO", "PROGRAMADA")
                            .contains(renovacion.getEstado()));
            if (tieneRenovacionVigente) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cancela primero la renovación pendiente o programada."
                );
            }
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

        List<Membresia> programadas =
                membresiaRepository.findByEstado("PROGRAMADA");
        for (Membresia membresia : programadas) {
            if (membresia.getFechaInicio() != null
                    && !membresia.getFechaInicio().isAfter(hoy)) {
                membresia.setEstado("ACTIVA");
                membresiaRepository.save(membresia);
            }
        }
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void ejecutarVencimientosAutomaticos() {
        actualizarMembresiasVencidas();
    }
}
