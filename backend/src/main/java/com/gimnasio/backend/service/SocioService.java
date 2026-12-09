
package com.gimnasio.backend.service;

import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.model.Usuario;
import com.gimnasio.backend.repository.SocioRepository;
import com.gimnasio.backend.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SocioService {

    private final SocioRepository socioRepository;
    private final UsuarioRepository usuarioRepository;

    public SocioService(
            SocioRepository socioRepository,
            UsuarioRepository usuarioRepository) {
        this.socioRepository = socioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Listar todos los socios
    public List<Socio> listarSocios() {
        return socioRepository.findAll();
    }

    // Buscar un socio por su ID
    public Socio buscarPorId(String id) {
        return socioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Socio no encontrado"
                ));
    }

    // Registrar un socio
    public Socio guardarSocio(Socio socio) {

        if (socioRepository.existsByDocumento(socio.getDocumento())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un socio con ese documento"
            );
        }
        if (socio.getCorreo() != null
                && usuarioRepository.existsByCorreoIgnoreCase(socio.getCorreo().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese correo ya está asociado a una cuenta.");
        }
        if (socio.getCorreo() != null
                && socioRepository.existsByCorreoIgnoreCase(socio.getCorreo().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un socio con ese correo.");
        }

        socio.setId(null);
        socio.setEstado("ACTIVO");

        return socioRepository.save(socio);
    }

    // Actualizar un socio
    public Socio actualizarSocio(String id, Socio datos) {

        Socio socioExistente = buscarPorId(id);

        if (socioRepository.existsByDocumentoAndIdNot(
                datos.getDocumento(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese documento ya pertenece a otro socio"
            );
        }

        Usuario cuenta = usuarioRepository.findBySocioId(id).orElse(null);
        String correo = datos.getCorreo();
        if (cuenta != null && (correo == null || correo.isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo de inicio de sesión no puede quedar vacío.");
        }
        if (correo != null && socioRepository.existsByCorreoIgnoreCase(correo.trim())
                && !correo.trim().equalsIgnoreCase(socioExistente.getCorreo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese correo ya pertenece a otro socio.");
        }
        if (correo != null && usuarioRepository.existsByCorreoIgnoreCase(correo.trim())
                && (cuenta == null || !correo.trim().equalsIgnoreCase(cuenta.getCorreo()))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese correo ya está asociado a otra cuenta.");
        }
        if (cuenta != null && correo != null) {
            cuenta.setCorreo(correo.trim().toLowerCase(java.util.Locale.ROOT));
            usuarioRepository.save(cuenta);
        }

        socioExistente.setNombre(datos.getNombre());
        socioExistente.setApellido(datos.getApellido());
        socioExistente.setDocumento(datos.getDocumento());
        socioExistente.setCorreo(datos.getCorreo());
        socioExistente.setTelefono(datos.getTelefono());
        socioExistente.setEstado(datos.getEstado());

        return socioRepository.save(socioExistente);
    }

    // Eliminar un socio
    public void eliminarSocio(String id) {
        Socio socio = buscarPorId(id);
        socioRepository.delete(socio);
    }
}
