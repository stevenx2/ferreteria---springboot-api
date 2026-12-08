package com.johan.ferreteria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 *DTO para las peticiones de creado de cuenta de usuario a un cliente existente.
 * Se puede ver que no tiene un atributo para los roles, esto es porque claramente un cliente siempre
 * va a tener el rol 'CLIENT'
 */
public record CreateAccountRequest(
        @NotBlank(message = "{client.username.notblank}")
        @Size(min = 4, max = 60, message = "{client.username.size}")
        String username,

        @NotBlank(message = "{client.password.notblank}")
        @Size(min = 8, max = 72, message = "{client.password.size}")
        String password
) {}



