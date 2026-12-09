package com.gimnasio.backend.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.gimnasio.backend.model.Entrenador;

public interface EntrenadorRepository extends MongoRepository<Entrenador, String> {
    Optional<Entrenador> findByDocumento(String documento);
}
