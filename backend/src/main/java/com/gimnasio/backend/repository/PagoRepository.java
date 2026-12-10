package com.gimnasio.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gimnasio.backend.model.Pago;

public interface PagoRepository extends MongoRepository<Pago, String> {

    Optional<Pago> findByMembresiaId(String membresiaId);

    boolean existsByMembresiaId(String membresiaId);

    List<Pago> findBySocioId(String socioId);

    List<Pago> findBySocioIdOrderByFechaPagoDesc(String socioId);
}