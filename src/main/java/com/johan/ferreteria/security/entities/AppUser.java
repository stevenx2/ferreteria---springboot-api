package com.johan.ferreteria.security.entities;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidad que representa los usuarios de la aplicación web.
 * un Client puede ser un AppUser, pero no al contrario. un usuario de la aplicación además puede ser un empleado
 * o un administrador
 * @see com.johan.ferreteria.entities.Client
 */
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "users")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AppUser {


    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer id;

    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true, length = 60)
    private String username;

    @EqualsAndHashCode.Include
    @Column(nullable = false)
    private String password;

    @EqualsAndHashCode.Include
    @Column(nullable = false)
    private Boolean enabled = true;

    @ManyToMany(fetch = FetchType.EAGER) // Cargo toda la lista de los roles de una vez.
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(
                    name = "role_name",
                    referencedColumnName = "role_name"
            )
    )
    private Set<Role> roles = new HashSet<>();
}
