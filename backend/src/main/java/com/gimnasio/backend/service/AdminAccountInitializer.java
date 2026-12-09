package com.gimnasio.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gimnasio.backend.model.RolUsuario;
import com.gimnasio.backend.model.Usuario;
import com.gimnasio.backend.repository.SocioRepository;
import com.gimnasio.backend.repository.UsuarioRepository;

@Component
public class AdminAccountInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final SocioRepository socioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String correo;
    private final String password;
    private final String nombre;

    public AdminAccountInitializer(
            UsuarioRepository usuarioRepository,
            SocioRepository socioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${gym.admin.email:}") String correo,
            @Value("${gym.admin.password:}") String password,
            @Value("${gym.admin.nombre:Administrador}") String nombre) {
        this.usuarioRepository = usuarioRepository;
        this.socioRepository = socioRepository;
        this.passwordEncoder = passwordEncoder;
        this.correo = correo;
        this.password = password;
        this.nombre = nombre;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (correo.isBlank() && password.isBlank()) {
            return;
        }
        if (correo.isBlank() || password.isBlank()) {
            throw new IllegalStateException(
                    "Configure GYM_ADMIN_EMAIL y GYM_ADMIN_PASSWORD juntos.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "GYM_ADMIN_PASSWORD debe tener entre 8 y 72 bytes.");
        }

        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        if (socioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new IllegalStateException(
                    "GYM_ADMIN_EMAIL ya está asociado a un perfil de socio.");
        }
        usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .ifPresentOrElse(usuario -> {
                    if (usuario.getRol() != RolUsuario.ADMINISTRADOR) {
                        throw new IllegalStateException(
                                "El correo configurado para el administrador pertenece a otra cuenta.");
                    }
                }, () -> {
                    Usuario administrador = new Usuario();
                    administrador.setNombre(nombre.trim());
                    administrador.setCorreo(correoNormalizado);
                    administrador.setPasswordHash(passwordEncoder.encode(password));
                    administrador.setRol(RolUsuario.ADMINISTRADOR);
                    usuarioRepository.save(administrador);
                });
    }
}
