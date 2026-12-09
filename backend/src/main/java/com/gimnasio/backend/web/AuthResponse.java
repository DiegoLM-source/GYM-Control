package com.gimnasio.backend.web;

public record AuthResponse(String token, UsuarioResponse usuario) {
}
