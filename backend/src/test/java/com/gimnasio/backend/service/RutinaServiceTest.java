package com.gimnasio.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gimnasio.backend.model.Rutina;
import com.gimnasio.backend.repository.RutinaRepository;

@ExtendWith(MockitoExtension.class)
class RutinaServiceTest {

    @Mock
    private RutinaRepository rutinaRepository;

    @InjectMocks
    private RutinaService rutinaService;

    @Test
    void savesRoutineUsingMemberIdentityAndExerciseDetails() {
        Rutina.Ejercicio ejercicio = new Rutina.Ejercicio(
                "Lunes",
                "Sentadilla",
                4,
                10,
                "Peso moderado");
        when(rutinaRepository.findById("socio-1")).thenReturn(Optional.empty());
        when(rutinaRepository.save(any(Rutina.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Rutina rutina = rutinaService.guardarRutina("socio-1", List.of(ejercicio));

        assertEquals("socio-1", rutina.getSocioId());
        assertEquals("Sentadilla", rutina.getEjercicios().getFirst().getNombre());
        assertEquals(4, rutina.getEjercicios().getFirst().getSeries());
    }
}
