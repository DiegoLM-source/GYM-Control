package com.gimnasio.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.gimnasio.backend.model.Rutina;
import com.gimnasio.backend.repository.RutinaRepository;

@Service
public class RutinaService {

    private final RutinaRepository rutinaRepository;

    public RutinaService(RutinaRepository rutinaRepository) {
        this.rutinaRepository = rutinaRepository;
    }

    public Optional<Rutina> obtenerRutina(String socioId) {
        return rutinaRepository.findById(socioId);
    }

    public Rutina guardarRutina(String socioId, List<Rutina.Ejercicio> ejercicios) {
        Rutina rutina = rutinaRepository.findById(socioId).orElseGet(Rutina::new);
        rutina.setSocioId(socioId);
        rutina.setEjercicios(ejercicios);
        rutina.setActualizadaEn(LocalDateTime.now());
        return rutinaRepository.save(rutina);
    }

    public void eliminarRutina(String socioId) {
        rutinaRepository.deleteById(socioId);
    }
}
