package com.gimnasio.backend.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.gimnasio.backend.model.Usuario;

public record UsuarioPrincipal(
        String id,
        String correo,
        String passwordHash,
        String rol,
        String socioId,
        boolean activo) implements UserDetails {

    public static UsuarioPrincipal from(Usuario usuario) {
        return new UsuarioPrincipal(
                usuario.getId(),
                usuario.getCorreo(),
                usuario.getPasswordHash(),
                usuario.getRol().name(),
                usuario.getSocioId(),
                usuario.isActivo());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
