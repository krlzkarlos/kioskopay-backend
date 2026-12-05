package com.kioscopay.dto;

import com.kioscopay.entity.Usuario;

public record UsuarioResponse(Long idUsuario, String nombres, String apellidos, String correo, String rol) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getIdUsuario(), u.getNombres(), u.getApellidos(), u.getCorreo(), u.getRol().getNombre());
    }
}
