package com.johan.ferreteria.security.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que representa los roles que puede tener un usuario dentro de la aplicación web
 * @see  com.johan.ferreteria.security.entities.AppUser
 */
@Setter
@Getter
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @Column(name = "role_name", length = 30)
    private String roleName;
}
