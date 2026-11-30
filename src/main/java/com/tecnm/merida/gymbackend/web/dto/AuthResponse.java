package com.tecnm.merida.gymbackend.web.dto;

public record AuthResponse(
        String token,
        String tipo,
        Long miembroId,
        String nombre,
        String correo
) {
    public AuthResponse(String token, Long miembroId, String nombre, String correo) {
        this(token, "Bearer", miembroId, nombre, correo);
    }
}