
package com.gimnasio.backend.repository;

import com.gimnasio.backend.model.Socio;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SocioRepository extends MongoRepository<Socio, String> {

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndIdNot(String documento, String id);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, String id);
}
