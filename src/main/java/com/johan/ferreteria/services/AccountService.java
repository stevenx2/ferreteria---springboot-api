package com.johan.ferreteria.services;

import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.dto.CreateAccountRequest;
import com.johan.ferreteria.dto.CreateStaffRequest;
import com.johan.ferreteria.dto.RegisterRequest;
import com.johan.ferreteria.security.dto.AppUserResponseDTO;

/**
 * firmas de métodos para el servicio encargado de crear los usuarios de la aplicación
 */
public interface AccountService {


    // crear un cliente con su usuario
    ClientResponseDTO register(RegisterRequest req);

    //crear un usuario a un cliente existente
    ClientResponseDTO createAccountForClient(Long clientId, CreateAccountRequest req);

    //crear un usuario ya sea para empleados o administradores
    AppUserResponseDTO createStaff(CreateStaffRequest req);
}
