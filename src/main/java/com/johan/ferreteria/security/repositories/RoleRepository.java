package com.johan.ferreteria.security.repositories;

import com.johan.ferreteria.security.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, String> {
}