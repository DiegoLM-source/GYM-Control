package com.gimnasio.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.gimnasio.backend.model.RolUsuario;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.model.Usuario;
import com.gimnasio.backend.repository.SocioRepository;
import com.gimnasio.backend.repository.UsuarioRepository;
import com.gimnasio.backend.web.UsuarioResponse;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final SocioRepository socioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            SocioRepository socioRepository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.socioRepository = socioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    public UsuarioResponse crearCuentaInterna(
            String nombre,
            String correo,
            String password,
            RolUsuario rol) {
        if (rol == null || rol == RolUsuario.SOCIO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se pueden crear cuentas de trabajador o administrador.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar 72 bytes.");
        }

        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        if (repository.existsByCorreoIgnoreCase(correoNormalizado)
                || socioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setRol(rol);
        return UsuarioResponse.from(repository.save(usuario));
    }

    public UsuarioResponse habilitarCuentaSocio(String socioId, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar 72 bytes.");
        }

        Socio socio = socioRepository.findById(socioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el socio."));
        String correo = socio.getCorreo() == null
                ? ""
                : socio.getCorreo().trim().toLowerCase(Locale.ROOT);
        if (correo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El socio debe tener un correo electrónico para habilitar su acceso.");
        }
        if (repository.findBySocioId(socioId).isPresent()
                || repository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El socio ya tiene una cuenta asociada.");
        }
        if (socioRepository.existsByCorreoIgnoreCaseAndIdNot(correo, socioId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo está asociado a más de un perfil de socio.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre((socio.getNombre() + " " + socio.getApellido()).trim());
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setRol(RolUsuario.SOCIO);
        usuario.setSocioId(socioId);
        try {
            return UsuarioResponse.from(repository.save(usuario));
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El socio ya tiene una cuenta asociada.",
                    exception);
        }
    }

    public UsuarioResponse cambiarEstado(
            String id,
            boolean activo,
            String administradorId) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la cuenta."));
        if (!activo && id.equals(administradorId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes desactivar tu propia cuenta.");
        }
        if (!activo && usuario.isActivo()
                && usuario.getRol() == RolUsuario.ADMINISTRADOR
                && usuarioRepositoryCountAdministradoresActivos() <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Debe permanecer al menos un administrador activo.");
        }
        usuario.setActivo(activo);
        return UsuarioResponse.from(repository.save(usuario));
    }

    public UsuarioResponse cambiarRol(
            String id,
            RolUsuario rol,
            String administradorId) {
        if (rol == null || rol == RolUsuario.SOCIO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El rol debe ser TRABAJADOR o ADMINISTRADOR.");
        }
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la cuenta."));
        if (usuario.isActivo()
                && usuario.getRol() == RolUsuario.ADMINISTRADOR
                && rol != RolUsuario.ADMINISTRADOR
                && usuarioRepositoryCountAdministradoresActivos() <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Debe permanecer al menos un administrador activo.");
        }
        usuario.setRol(rol);
        return UsuarioResponse.from(repository.save(usuario));
    }

    public UsuarioResponse restablecerPassword(
            String id,
            String password,
            String administradorId) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar 72 bytes.");
        }
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la cuenta."));
        usuario.setPasswordHash(passwordEncoder.encode(password));
        return UsuarioResponse.from(repository.save(usuario));
    }

    private long usuarioRepositoryCountAdministradoresActivos() {
        return repository.countByRolAndActivoTrue(RolUsuario.ADMINISTRADOR);
    }
}
