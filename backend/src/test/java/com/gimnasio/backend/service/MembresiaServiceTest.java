package com.gimnasio.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.gimnasio.backend.model.Membresia;
import com.gimnasio.backend.model.Plan;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.repository.MembresiaRepository;
import com.gimnasio.backend.repository.PlanRepository;
import com.gimnasio.backend.repository.SocioRepository;

@ExtendWith(MockitoExtension.class)
class MembresiaServiceTest {

    @Mock
    private MembresiaRepository membresiaRepository;

    @Mock
    private SocioRepository socioRepository;

    @Mock
    private PlanRepository planRepository;

    @InjectMocks
    private MembresiaService membresiaService;

    @Test
    void newMembershipRemainsPendingUntilPayment() {
        Socio socio = new Socio("Ana", "García", "12345", "ana@example.com", "3000000000");
        socio.setId("socio-1");
        Plan plan = new Plan();
        plan.setId("plan-1");
        plan.setNombre("Mensual");
        plan.setDuracionDias(30);
        plan.setPrecio(50000);
        plan.setActivo(true);

        when(membresiaRepository.findByEstado("ACTIVA")).thenReturn(List.of());
        when(membresiaRepository.findByEstado("PROGRAMADA")).thenReturn(List.of());
        when(socioRepository.findById("socio-1")).thenReturn(Optional.of(socio));
        when(planRepository.findById("plan-1")).thenReturn(Optional.of(plan));
        when(membresiaRepository.existsBySocioIdAndEstado("socio-1", "ACTIVA"))
                .thenReturn(false);
        when(membresiaRepository.existsBySocioIdAndEstado("socio-1", "PENDIENTE_PAGO"))
                .thenReturn(false);
        when(membresiaRepository.existsBySocioIdAndEstado("socio-1", "PROGRAMADA"))
                .thenReturn(false);
        when(membresiaRepository.save(any(Membresia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Membresia membresia = membresiaService.registrarMembresia("socio-1", "plan-1");

        assertEquals("PENDIENTE_PAGO", membresia.getEstado());
        assertNull(membresia.getFechaInicio());
        assertNull(membresia.getFechaVencimiento());
        assertEquals(30, membresia.getDuracionDiasContratada());
    }

    @Test
    void renewalUsesSelectedPlanAndWaitsForPayment() {
        Membresia actual = new Membresia();
        actual.setId("membresia-actual");
        actual.setSocioId("socio-1");
        actual.setEstado("ACTIVA");
        actual.setFechaInicio(LocalDate.now().minusDays(10));
        actual.setFechaVencimiento(LocalDate.now().plusDays(20));

        Socio socio = new Socio("Ana", "García", "12345", "ana@example.com", "3000000000");
        socio.setId("socio-1");
        Plan plan = new Plan();
        plan.setId("plan-2");
        plan.setNombre("Trimestral");
        plan.setDuracionDias(90);
        plan.setPrecio(120000);
        plan.setActivo(true);

        when(membresiaRepository.findByEstado("ACTIVA")).thenReturn(List.of(actual));
        when(membresiaRepository.findByEstado("PROGRAMADA")).thenReturn(List.of());
        when(membresiaRepository.findById("membresia-actual")).thenReturn(Optional.of(actual));
        when(membresiaRepository.existsBySocioIdAndEstado("socio-1", "PENDIENTE_PAGO"))
                .thenReturn(false);
        when(membresiaRepository.existsBySocioIdAndEstado("socio-1", "PROGRAMADA"))
                .thenReturn(false);
        when(socioRepository.findById("socio-1")).thenReturn(Optional.of(socio));
        when(planRepository.findById("plan-2")).thenReturn(Optional.of(plan));
        when(membresiaRepository.save(any(Membresia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Membresia renovacion = membresiaService.renovarMembresia(
                "socio-1",
                "membresia-actual",
                "plan-2");

        assertEquals("PENDIENTE_PAGO", renovacion.getEstado());
        assertEquals("plan-2", renovacion.getPlanId());
        assertEquals("membresia-actual", renovacion.getRenovacionDeMembresiaId());
        assertNull(renovacion.getFechaInicio());
    }

    @Test
    void paidRenewalStartsTheDayAfterTheCurrentMembershipExpires() {
        Membresia anterior = new Membresia();
        anterior.setId("membresia-actual");
        anterior.setSocioId("socio-1");
        anterior.setEstado("ACTIVA");
        anterior.setFechaVencimiento(LocalDate.now().plusDays(2));

        Membresia renovacion = new Membresia();
        renovacion.setId("renovacion-1");
        renovacion.setSocioId("socio-1");
        renovacion.setEstado("PENDIENTE_PAGO");
        renovacion.setRenovacionDeMembresiaId("membresia-actual");
        renovacion.setDuracionDiasContratada(30);

        when(membresiaRepository.findByEstado("ACTIVA")).thenReturn(List.of(anterior));
        when(membresiaRepository.findByEstado("PROGRAMADA")).thenReturn(List.of());
        when(membresiaRepository.findById("renovacion-1")).thenReturn(Optional.of(renovacion));
        when(membresiaRepository.findById("membresia-actual")).thenReturn(Optional.of(anterior));
        when(membresiaRepository.save(any(Membresia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Membresia activada = membresiaService.activarTrasPago("renovacion-1", LocalDate.now());

        assertEquals(LocalDate.now().plusDays(3), activada.getFechaInicio());
        assertEquals(LocalDate.now().plusDays(32), activada.getFechaVencimiento());
        assertEquals("PROGRAMADA", activada.getEstado());
    }

    @Test
    void programmedRenewalBecomesActiveOnItsStartDate() {
        Membresia renovacion = new Membresia();
        renovacion.setEstado("PROGRAMADA");
        renovacion.setFechaInicio(LocalDate.now());
        when(membresiaRepository.findByEstado("ACTIVA")).thenReturn(List.of());
        when(membresiaRepository.findByEstado("PROGRAMADA")).thenReturn(List.of(renovacion));
        when(membresiaRepository.save(any(Membresia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        membresiaService.actualizarMembresiasVencidas();

        assertEquals("ACTIVA", renovacion.getEstado());
    }

    @Test
    void memberCannotCancelAnotherMembersMembership() {
        Membresia membresia = new Membresia();
        membresia.setId("membresia-1");
        membresia.setSocioId("socio-2");
        when(membresiaRepository.findById("membresia-1")).thenReturn(Optional.of(membresia));

        org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class,
                () -> membresiaService.cancelarMembresiaSocio("socio-1", "membresia-1"));

        verify(membresiaRepository, never()).save(eq(membresia));
    }

    @Test
    void activeMembershipCannotBeCancelledUntilItsRenewalIsCancelled() {
        Membresia actual = new Membresia();
        actual.setId("membresia-actual");
        actual.setSocioId("socio-1");
        actual.setEstado("ACTIVA");
        Membresia renovacion = new Membresia();
        renovacion.setEstado("PROGRAMADA");
        when(membresiaRepository.findByEstado("ACTIVA")).thenReturn(List.of(actual));
        when(membresiaRepository.findByEstado("PROGRAMADA")).thenReturn(List.of());
        when(membresiaRepository.findById("membresia-actual")).thenReturn(Optional.of(actual));
        when(membresiaRepository.findByRenovacionDeMembresiaId("membresia-actual"))
                .thenReturn(List.of(renovacion));

        org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class,
                () -> membresiaService.cancelarMembresiaSocio("socio-1", "membresia-actual"));

        verify(membresiaRepository, never()).save(eq(actual));
    }
}
