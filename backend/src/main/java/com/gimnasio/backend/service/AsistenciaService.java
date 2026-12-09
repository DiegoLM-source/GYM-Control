package com.gimnasio.backend.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.gimnasio.backend.model.Asistencia;
import com.gimnasio.backend.model.Membresia;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.repository.AsistenciaRepository;
import com.gimnasio.backend.repository.MembresiaRepository;
import com.gimnasio.backend.repository.SocioRepository;

@Service
public class AsistenciaService {
    private final AsistenciaRepository asistencias;
    private final SocioRepository socios;
    private final MembresiaRepository membresias;

    public AsistenciaService(AsistenciaRepository asistencias, SocioRepository socios, MembresiaRepository membresias) {
        this.asistencias = asistencias;
        this.socios = socios;
        this.membresias = membresias;
    }

    public List<Asistencia> listar(LocalDate fecha) {
        if (fecha == null) return asistencias.findAll();
        return asistencias.findByFechaHoraBetweenOrderByFechaHoraDesc(fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
    }

    public Asistencia registrar(String socioId, String observacion) {
        Socio socio = socios.findById(socioId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el socio."));
        if (!"ACTIVO".equalsIgnoreCase(socio.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT, "El socio está inactivo.");
        List<Membresia> activas = membresias.findBySocioId(socioId).stream()
                .filter(membresia -> "ACTIVA".equalsIgnoreCase(membresia.getEstado()))
                .filter(membresia -> membresia.getFechaVencimiento() == null
                        || !LocalDate.now().isAfter(membresia.getFechaVencimiento()))
                .toList();
        if (activas.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "El socio no tiene una membresía activa.");
        var ahora = java.time.LocalDateTime.now();
        if (asistencias.existsBySocioIdAndFechaHoraBetween(socioId, ahora.toLocalDate().atStartOfDay(), ahora.toLocalDate().plusDays(1).atStartOfDay()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La asistencia de este socio ya fue registrada hoy.");
        Asistencia asistencia = new Asistencia();
        asistencia.setSocioId(socioId);
        asistencia.setNombreSocio(socio.getNombre() + " " + socio.getApellido());
        asistencia.setFechaHora(ahora);
        asistencia.setObservacion(observacion == null ? "" : observacion.trim());
        return asistencias.save(asistencia);
    }
}
