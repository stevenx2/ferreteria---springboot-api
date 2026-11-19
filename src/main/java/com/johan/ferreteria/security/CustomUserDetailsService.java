package com.johan.ferreteria.security;


import com.johan.ferreteria.security.entities.AppUser;
import com.johan.ferreteria.security.repositories.AppUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * UserDetailsService de la aplicación. Construye las credenciales de los usuarios para iniciar sesión
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public CustomUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // encuntro al usuario o lanzo excepción
        AppUser appUser = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found: " + username
                        )
                );

        //Construye y retorno al usuario
        return User.builder()
                .username(appUser.getUsername())
                .password(appUser.getPassword())
                .disabled(!Boolean.TRUE.equals(appUser.getEnabled()))
                .authorities(
                        appUser.getRoles().stream()
                                .map(role -> new SimpleGrantedAuthority(
                                        "ROLE_" + role.getRoleName() // construye el nombre del rol completo (ej:ROLE_ADMIN)
                                ))
                                .collect(Collectors.toList())
                )
                .build();
    }
}
