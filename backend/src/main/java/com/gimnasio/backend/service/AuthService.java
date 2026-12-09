package com.gimnasio.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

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
import com.gimnasio.backend.security.JwtTokenService;
import com.gimnasio.backend.security.UsuarioPrincipal;
import com.gimnasio.backend.web.AuthResponse;
import com.gimnasio.backend.web.UsuarioResponse;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final SocioRepository socioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;
    private final Map<String, IntentoLogin> intentosLogin = new ConcurrentHashMap<>();
    private static final int INTENTOS_MAXIMOS = 5;
    private static final long BLOQUEO_MS = 15 * 60 * 1000L;

    public AuthService(
            UsuarioRepository usuarioRepository,
            SocioRepository socioRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.socioRepository = socioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public AuthResponse registrarSocio(
            String nombre,
            String apellido,
            String documento,
            String correo,
            String telefono,
            String password) {
        String correoNormalizado = normalizarCorreo(correo);
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar 72 bytes.");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correoNormalizado)
                || socioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo.");
        }
        if (socioRepository.existsByDocumento(documento.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una ficha con ese documento. Solicita al administrador habilitar el acceso a tu perfil.");
        }

        Socio socio = new Socio();
        socio.setNombre(nombre.trim());
        socio.setApellido(apellido.trim());
        socio.setDocumento(documento.trim());
        socio.setCorreo(correoNormalizado);
        socio.setTelefono(telefono == null ? "" : telefono.trim());
        socio.setEstado("ACTIVO");
        Socio socioGuardado = socioRepository.save(socio);

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim() + " " + apellido.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setRol(RolUsuario.SOCIO);
        usuario.setSocioId(socioGuardado.getId());

        try {
            return crearSesion(usuarioRepository.save(usuario));
        } catch (DuplicateKeyException exception) {
            socioRepository.deleteById(socioGuardado.getId());
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo.",
                    exception);
        }
    }

    public AuthResponse iniciarSesion(String correo, String password) {
        String clave = correo.trim().toLowerCase(Locale.ROOT);
        AtomicReference<Usuario> usuarioAutenticado = new AtomicReference<>();
        AtomicReference<Boolean> bloqueado = new AtomicReference<>(false);

        intentosLogin.compute(clave, (correoClave, intento) -> {
            long ahora = System.currentTimeMillis();
            if (intento != null && intento.bloqueadoHasta > ahora) {
                bloqueado.set(true);
                return intento;
            }

            IntentoLogin intentoActual = intento == null || intento.bloqueadoHasta > 0
                    ? new IntentoLogin()
                    : intento;
            Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(
                            normalizarCorreo(correo))
                    .filter(Usuario::isActivo)
                    .filter(cuenta -> passwordEncoder.matches(
                            password, cuenta.getPasswordHash()))
                    .orElse(null);
            if (usuario != null) {
                usuarioAutenticado.set(usuario);
                return null;
            }

            intentoActual.cantidad++;
            if (intentoActual.cantidad >= INTENTOS_MAXIMOS) {
                intentoActual.bloqueadoHasta = ahora + BLOQUEO_MS;
            }
            return intentoActual;
        });

        if (bloqueado.get()) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos fallidos. Espera 15 minutos antes de volver a intentar.");
        }
        Usuario usuario = usuarioAutenticado.get();
        if (usuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos.");
        }
        return crearSesion(usuario);
    }

    public UsuarioResponse obtenerUsuario(UsuarioPrincipal principal) {
        Usuario usuario = usuarioRepository.findById(principal.id())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "La cuenta ya no está disponible."));
        return UsuarioResponse.from(usuario);
    }

    public AuthResponse renovarSesion(UsuarioPrincipal principal) {
        Usuario usuario = usuarioRepository.findById(principal.id())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "La cuenta ya no está disponible."));
        return crearSesion(usuario);
    }

    private AuthResponse crearSesion(Usuario usuario) {
        return new AuthResponse(
                tokenService.crearToken(usuario),
                UsuarioResponse.from(usuario));
    }

    private static class IntentoLogin {
        private int cantidad;
        private long bloqueadoHasta;
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
