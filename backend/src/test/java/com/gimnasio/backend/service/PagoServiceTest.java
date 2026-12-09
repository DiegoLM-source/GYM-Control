package com.gimnasio.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gimnasio.backend.model.Membresia;
import com.gimnasio.backend.model.Pago;
import com.gimnasio.backend.repository.MembresiaRepository;
import com.gimnasio.backend.repository.PagoRepository;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private MembresiaRepository membresiaRepository;

    @Mock
    private MembresiaService membresiaService;

    @InjectMocks
    private PagoService pagoService;

    @Test
    void simulatedPaymentActivatesTheOwnedPendingMembership() {
        Membresia membresia = new Membresia();
        membresia.setId("membresia-1");
        membresia.setSocioId("socio-1");
        membresia.setNombreSocio("Ana García");
        membresia.setDocumentoSocio("12345");
        membresia.setNombrePlan("Mensual");
        membresia.setPrecioContratado(new BigDecimal("50000"));
        membresia.setEstado("PENDIENTE_PAGO");

        when(membresiaRepository.findById("membresia-1"))
                .thenReturn(Optional.of(membresia));
        when(pagoRepository.findByMembresiaId("membresia-1"))
                .thenReturn(Optional.empty());
        when(pagoRepository.existsByMembresiaId("membresia-1"))
                .thenReturn(false);
        when(pagoRepository.save(any(Pago.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Pago pago = pagoService.registrarPagoSimulado("socio-1", "membresia-1");

        assertEquals("SIMULACION", pago.getMetodoPago());
        assertEquals("PAGADO", pago.getEstado());
        assertEquals(new BigDecimal("50000"), pago.getValor());
        verify(membresiaService).activarTrasPago(
                eq("membresia-1"),
                any(LocalDate.class));
    }
}
