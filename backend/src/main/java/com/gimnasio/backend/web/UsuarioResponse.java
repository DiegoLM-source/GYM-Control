package com.gimnasio.backend.web;

import com.gimnasio.backend.model.RolUsuario;
import com.gimnasio.backend.model.Usuario;

public record UsuarioResponse(
        String id,
        String nombre,
        String correo,
        RolUsuario rol,
        String socioId,
        boolean activo) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.getSocioId(),
                usuario.isActivo());
    }
}
