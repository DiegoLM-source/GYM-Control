package com.gimnasio.backend.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.gimnasio.backend.model.Entrenador;
import com.gimnasio.backend.repository.EntrenadorRepository;

@Service
public class EntrenadorService {
    private final EntrenadorRepository repository;
    public EntrenadorService(EntrenadorRepository repository) { this.repository = repository; }
    public List<Entrenador> listar() { return repository.findAll(); }
    public Entrenador guardar(Entrenador entrenador) {
        validar(entrenador);
        if (repository.findByDocumento(entrenador.getDocumento()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un entrenador con ese documento.");
        entrenador.setId(null);
        return repository.save(entrenador);
    }
    public Entrenador actualizar(String id, Entrenador datos) {
        validar(datos);
        Entrenador actual = repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el entrenador."));
        repository.findByDocumento(datos.getDocumento()).filter(otro -> !otro.getId().equals(id)).ifPresent(otro -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un entrenador con ese documento."); });
        actual.setNombre(datos.getNombre().trim()); actual.setApellido(datos.getApellido().trim());
        actual.setDocumento(datos.getDocumento().trim()); actual.setCorreo(normalizarOpcional(datos.getCorreo()));
        actual.setTelefono(normalizarOpcional(datos.getTelefono())); actual.setEspecialidad(datos.getEspecialidad().trim());
        actual.setActivo(datos.isActivo());
        return repository.save(actual);
    }
    public void eliminar(String id) {
        if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el entrenador.");
        repository.deleteById(id);
    }
    private void validar(Entrenador e) {
        if (e.getNombre() == null || e.getNombre().isBlank() || e.getApellido() == null || e.getApellido().isBlank() || e.getDocumento() == null || e.getDocumento().isBlank() || e.getEspecialidad() == null || e.getEspecialidad().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre, apellido, documento y especialidad son obligatorios.");
    }
    private String normalizarOpcional(String valor) { return valor == null ? "" : valor.trim(); }
}
