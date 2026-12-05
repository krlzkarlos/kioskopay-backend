package com.kioscopay.dto;

public record LoginResponse(String token, String tipo, String rol, String nombres, String correo) {

    public static LoginResponse bearer(String token, String rol, String nombres, String correo) {
        return new LoginResponse(token, "Bearer", rol, nombres, correo);
    }
}
