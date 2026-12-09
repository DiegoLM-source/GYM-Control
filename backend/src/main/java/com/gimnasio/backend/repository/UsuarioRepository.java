package com.gimnasio.backend.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gimnasio.backend.model.RolUsuario;
import com.gimnasio.backend.model.Usuario;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    Optional<Usuario> findBySocioId(String socioId);

    boolean existsByCorreoIgnoreCase(String correo);

    long countByRolAndActivoTrue(RolUsuario rol);
}
