package com.johan.ferreteria.security;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }



    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth ->
                        auth
                                // PRODUCTOS: cualquiera puede hacer peticiones GET de los productos
                                .requestMatchers(HttpMethod.GET, "/v1/products/**")
                                .hasAnyRole("CLIENT", "EMPLOYEE", "ADMIN")

                                // las otras peticiones de productos (PUT,POST y DELETE) solo las pueden realizar empleados y administradores
                                .requestMatchers("/v1/products/**")
                                .hasAnyRole("EMPLOYEE", "ADMIN")


                                // Solo empleados y administradores pueden hacer peticiones a los endpoints de los proveedores (GET,POST,PUT,DELETE)
                                .requestMatchers("/v1/suppliers/**")
                                .hasAnyRole("EMPLOYEE", "ADMIN")


                                /**
                                 * CLIENTES:-------------------------------------------------------------------------------------------------------
                                 *
                                 */

                                //cualquiera puede registrar un nuevo usuarios con rol 'CLIENT'
                                .requestMatchers(HttpMethod.POST, "/v1/auth/register").permitAll()


                                 //solo administradores pueden activar y desactivar clientes
                                .requestMatchers(HttpMethod.POST,"/v1/clients/*/activate","/v1/clients/*/deactivate")
                                .hasRole("ADMIN")
                                /**
                                 * solo usuarios con rol 'EMPLOYEE' y 'ADMIN' pueden crear clientes de manera presencial
                                 * y asignar un usuario a clientes existentes
                                 */

                                .requestMatchers(HttpMethod.POST, "/v1/clients/**")
                                .hasAnyRole("EMPLOYEE", "ADMIN")


                                // solo usuarios con rol 'CLIENT' pueden editar sus propios datos
                                .requestMatchers(HttpMethod.PUT, "/v1/clients/me").hasRole("CLIENT")

                                // usuarios con rol 'EMPLOYEE' y 'ADMIN' pueden editar a todos los clientes
                                .requestMatchers(HttpMethod.PUT, "/v1/clients/**")
                                .hasAnyRole("EMPLOYEE", "ADMIN")


                                // cliente solo puede obtenerse a si mismo
                                .requestMatchers(HttpMethod.GET, "/v1/clients/me").hasRole("CLIENT")

                                // empleados y administradores pueden acceder a todos los demás endpoints
                                .requestMatchers(HttpMethod.GET, "/v1/clients/**")
                                .hasAnyRole("EMPLOYEE", "ADMIN")

                                /**
                                 * USUARIOS -------------------------------------------------------------------------------------------------------
                                 */
                                .requestMatchers("/v1/users/**")
                                .hasRole("ADMIN")



                                .anyRequest().authenticated())


                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
