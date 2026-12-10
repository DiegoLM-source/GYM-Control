package com.gimnasio.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.gimnasio.backend.model.Membresia;
import com.gimnasio.backend.model.Pago;
import com.gimnasio.backend.repository.MembresiaRepository;
import com.gimnasio.backend.repository.PagoRepository;
import com.gimnasio.backend.service.MembresiaService;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final MembresiaRepository membresiaRepository;
    private final MembresiaService membresiaService;

    private static final Set<String> METODOS_PERMITIDOS = Set.of(
        "EFECTIVO",
        "TRANSFERENCIA",
        "TARJETA_DEBITO",
        "TARJETA_CREDITO",
        "SIMULACION"
    );

    public PagoService(
        PagoRepository pagoRepository,
        MembresiaRepository membresiaRepository,
        MembresiaService membresiaService
    ) {
        this.pagoRepository = pagoRepository;
        this.membresiaRepository = membresiaRepository;
        this.membresiaService = membresiaService;
    }

    public List<Pago> obtenerPagos() {
        return pagoRepository.findAll(
            Sort.by(Sort.Direction.DESC, "fechaPago")
        );
    }

    public List<Pago> obtenerPagosPorSocio(String socioId) {
        return pagoRepository.findBySocioIdOrderByFechaPagoDesc(socioId);
    }

    public Pago obtenerPago(String id) {
        return pagoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "El pago no existe."
            ));
    }

    public Pago registrarPago(String membresiaId, String metodoPago) {

        if (membresiaId == null || membresiaId.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La membresía es obligatoria."
            );
        }

        if (metodoPago == null || metodoPago.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El método de pago es obligatorio."
            );
        }

        metodoPago = metodoPago.trim().toUpperCase();

        if (!METODOS_PERMITIDOS.contains(metodoPago)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El método de pago no es válido."
            );
        }

        Membresia membresia = membresiaRepository.findById(membresiaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "La membresía no existe."
            ));

        if (pagoRepository.existsByMembresiaId(membresiaId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Esta membresía ya tiene un pago registrado."
            );
        }

        if ("CANCELADA".equalsIgnoreCase(membresia.getEstado())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se puede registrar un pago para una membresía cancelada."
            );
        }

        if (!"PENDIENTE_PAGO".equalsIgnoreCase(membresia.getEstado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La membresía no está pendiente de pago."
            );
        }

        BigDecimal valor = membresia.getPrecioContratado();

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El valor de la membresía no es válido."
            );
        }

        Pago pago = new Pago();

        pago.setMembresiaId(membresia.getId());
        pago.setSocioId(membresia.getSocioId());
        pago.setNombreSocio(membresia.getNombreSocio());
        pago.setDocumentoSocio(membresia.getDocumentoSocio());
        pago.setNombrePlan(membresia.getNombrePlan());

        pago.setValor(valor);

        pago.setMetodoPago(metodoPago);
        pago.setFechaPago(LocalDateTime.now());
        pago.setEstado("PAGADO");

        Pago pagoGuardado = pagoRepository.save(pago);
        membresiaService.activarTrasPago(
            membresia.getId(),
            pagoGuardado.getFechaPago().toLocalDate()
        );
        return pagoGuardado;
    }

    public Pago registrarPagoSimulado(String socioId, String membresiaId) {
        Membresia membresia = membresiaRepository.findById(membresiaId)
            .filter(registro -> socioId.equals(registro.getSocioId()))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No se encontró la membresía."
            ));

        Pago pagoExistente = pagoRepository.findByMembresiaId(membresiaId)
            .orElse(null);
        if (pagoExistente != null) {
            if ("PENDIENTE_PAGO".equalsIgnoreCase(membresia.getEstado())) {
                membresiaService.activarTrasPago(
                    membresiaId,
                    pagoExistente.getFechaPago().toLocalDate()
                );
                return pagoExistente;
            }
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Esta membresía ya tiene un pago registrado."
            );
        }

        return registrarPago(membresiaId, "SIMULACION");
    }
}