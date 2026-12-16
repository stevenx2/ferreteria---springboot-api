package com.johan.ferreteria.entities;

import com.johan.ferreteria.security.entities.AppUser;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 
 * Client
 * Entidad de la base de datos que representa a los clientes que hacen compras de productos
 */

@EqualsAndHashCode 
@ToString 
@Setter 
@Getter 
@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "client_id")
    private Long id;


    @Column(name = "name", unique = true)
    private String name;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "address ")
    private String address;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    /**
     * un cliente puede tener un usuario si está registrado en una app web o aplicación de cualquier tipo
     */
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne
    @JoinColumn(name = "user_id",unique = true)
    private AppUser user;
}
