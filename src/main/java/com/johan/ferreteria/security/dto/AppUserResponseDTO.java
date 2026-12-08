package com.johan.ferreteria.security.dto;

// DTO para las respuestas a peticiones para datos de usuario. solo se expone lo necesario
public record AppUserResponseDTO(
        Integer id,
        String username,
        Boolean enabled

) {
}
