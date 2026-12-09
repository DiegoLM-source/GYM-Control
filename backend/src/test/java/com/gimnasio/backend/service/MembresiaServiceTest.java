package com.gimnasio.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        when(socioRepository.findById("socio-1")).thenReturn(Optional.of(socio));
        when(planRepository.findById("plan-1")).thenReturn(Optional.of(plan));
        when(membresiaRepository.existsBySocioIdAndEstado("socio-1", "ACTIVA"))
                .thenReturn(false);
        when(membresiaRepository.existsBySocioIdAndEstado("socio-1", "PENDIENTE_PAGO"))
                .thenReturn(false);
        when(membresiaRepository.save(any(Membresia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Membresia membresia = membresiaService.registrarMembresia("socio-1", "plan-1");

        assertEquals("PENDIENTE_PAGO", membresia.getEstado());
        assertNull(membresia.getFechaInicio());
        assertNull(membresia.getFechaVencimiento());
        assertEquals(30, membresia.getDuracionDiasContratada());
    }
}
