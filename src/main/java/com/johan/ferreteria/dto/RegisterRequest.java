package com.johan.ferreteria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO para petición de creado de un cliente y su usuario
 * @param username nombre de usuario del cliente
 * @param password contraseña para iniciar sesión
 * @param name nombre del cliente (no username)
 * @param phoneNumber
 * @param address
 */
public record RegisterRequest(
        @NotBlank(message = "{client.username.notblank}")
        @Size(min = 4, max = 60, message = "{client.username.size}")
        String username,

        @NotBlank(message = "{client.password.notblank}")
        @Size(min = 8, max = 72, message = "{client.password.size}")
        String password,

        @NotBlank(message = "{client.name.notblank}")
        @Size(min = 2, max = 100, message = "{client.name.size}")
        String name,

        @NotBlank(message = "{client.phone.notblank}")
        @Pattern(regexp = "^[0-9]{10}$", message = "{client.phone.pattern}")
        String phoneNumber,

        @Size(max = 200, message = "{client.address.size}")
        String address
) {
}



