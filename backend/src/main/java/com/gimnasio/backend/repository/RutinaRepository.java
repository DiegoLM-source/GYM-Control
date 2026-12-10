package com.gimnasio.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gimnasio.backend.model.Rutina;

public interface RutinaRepository extends MongoRepository<Rutina, String> {
}
