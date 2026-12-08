package com.johan.ferreteria.security.repositories;

import com.johan.ferreteria.security.entities.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * repositorio de los usuarios de la aplicación
 */
public interface AppUserRepository extends JpaRepository<AppUser,Integer> {

    /**
     * Este es el único método que se usa en este repositorio. Es usado en el UserDetailsService
     */
    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
