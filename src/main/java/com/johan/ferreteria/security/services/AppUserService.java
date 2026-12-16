package com.johan.ferreteria.security.services;

import com.johan.ferreteria.security.dto.AppUserResponseDTO;


/**
 * reglas de servicio de usuarios
 */
public interface AppUserService {

    AppUserResponseDTO findById(Integer id);
}
