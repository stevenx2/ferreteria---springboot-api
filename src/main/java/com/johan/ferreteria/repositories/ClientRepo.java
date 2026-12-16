package com.johan.ferreteria.repositories;

import com.johan.ferreteria.entities.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface ClientRepo extends JpaRepository<Client, Long> {

    Iterable<Client> findByName(String name);

    Iterable<Client> findByNameContaining(String name);

    boolean existsByName(String name);

    Optional<Client> findByUser_username(String username);

    Page<Client> findByActiveTrue(Pageable pageable);
}
