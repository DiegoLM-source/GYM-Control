package com.gimnasio.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.gimnasio.backend.model.Pago;
import com.gimnasio.backend.service.PagoService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    public record CrearPagoRequest(
        @NotBlank(message = "La membresía es obligatoria")
        String membresiaId,

        @NotBlank(message = "El método de pago es obligatorio")
        String metodoPago
    ) {
    }

    @GetMapping
    public List<Pago> obtenerPagos() {
        return pagoService.obtenerPagos();
    }

    @GetMapping("/socio/{socioId}")
    public List<Pago> obtenerPagosPorSocio(
        @PathVariable String socioId
    ) {
        return pagoService.obtenerPagosPorSocio(socioId);
    }

    @GetMapping("/{id}")
    public Pago obtenerPago(@PathVariable String id) {
        return pagoService.obtenerPago(id);
    }

    @PostMapping
    public ResponseEntity<Pago> registrarPago(
        @Valid @RequestBody CrearPagoRequest request
    ) {
        Pago pago = pagoService.registrarPago(
            request.membresiaId(),
            request.metodoPago()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(pago);
    }
}