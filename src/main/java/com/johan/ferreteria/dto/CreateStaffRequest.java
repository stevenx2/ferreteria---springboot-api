package com.johan.ferreteria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 *
 * DTO para crear usuario a un personal. Recibe una lista de roles, actualmente para el personal solo hay roles de
 * 'ADMIN' y 'EMPLOYEE'
 */
public record CreateStaffRequest(
        @NotBlank(message = "{staff.username.notblank}")
        @Size(min = 4, max = 60, message = "{staff.username.size}")
        String username,

        @NotBlank(message = "{staff.password.notblank}")
        @Size(min = 8, max = 72, message = "{staff.password.size}")
        String password,

        @NotEmpty(message = "{staff.roles.notempty}")
        Set<
                @NotBlank(message = "{staff.roles.notblank}")
                @Pattern(regexp = "ADMIN|EMPLOYEE", message = "{staff.roles.pattern}")
                        String
                > roles
) {
}