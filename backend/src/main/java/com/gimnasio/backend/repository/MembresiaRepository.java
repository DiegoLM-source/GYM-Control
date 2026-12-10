package com.gimnasio.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gimnasio.backend.model.Membresia;

public interface MembresiaRepository extends MongoRepository<Membresia, String> {

    List<Membresia> findBySocioId(String socioId);

    List<Membresia> findByRenovacionDeMembresiaId(String membresiaId);

    List<Membresia> findByEstado(String estado);

    boolean existsBySocioIdAndEstado(String socioId, String estado);
}
