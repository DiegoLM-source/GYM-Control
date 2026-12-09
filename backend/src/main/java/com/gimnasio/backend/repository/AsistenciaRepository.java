package com.gimnasio.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.gimnasio.backend.model.Asistencia;

public interface AsistenciaRepository extends MongoRepository<Asistencia, String> {
    List<Asistencia> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime desde, LocalDateTime hasta);
    boolean existsBySocioIdAndFechaHoraBetween(String socioId, LocalDateTime desde, LocalDateTime hasta);
}
