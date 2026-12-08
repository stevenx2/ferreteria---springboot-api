package com.johan.ferreteria.services.impl;

import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.dto.CreateAccountRequest;
import com.johan.ferreteria.dto.CreateStaffRequest;
import com.johan.ferreteria.dto.RegisterRequest;
import com.johan.ferreteria.entities.Client;
import com.johan.ferreteria.problem.BadRequestException;
import com.johan.ferreteria.problem.ResourceNotFoundException;
import com.johan.ferreteria.repositories.ClientRepo;
import com.johan.ferreteria.security.dto.AppUserResponseDTO;
import com.johan.ferreteria.security.entities.AppUser;
import com.johan.ferreteria.security.repositories.AppUserRepository;
import com.johan.ferreteria.security.repositories.RoleRepository;
import com.johan.ferreteria.services.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Servicio encargado de todo lo relacionado con la creación de cuentas de usuarios
 */
@Transactional
@RequiredArgsConstructor
@Service
public class AccountServiceImpl implements AccountService {


    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ClientRepo clientRepository;
    private final MessageSource messageSource;
    private final PasswordEncoder passwordEncoder;


    /**
     * Crear un cliente con su usuario
     * @param req DTO que contiene los datos del cliente y del usuario
     * @see com.johan.ferreteria.dto.RegisterRequest
     * @return Los datos del cliente (no los datos del usuario)
     */
    @Override
    public ClientResponseDTO register(RegisterRequest req) {
        AppUser user = createUser(req.username(), req.password(), Set.of("CLIENT")); // creo el usuario
        //creo el cliente
        Client client = new Client();
        client.setName(req.name());
        client.setPhoneNumber(req.phoneNumber());
        client.setAddress(req.address());
        client.setUser(user); // le asigno el usuaro al cliente
        return toDto(clientRepository.save(client)); // guardo el ciente y retorno su DTO
    }


    /**
     * Crear una cuenta de usuario a un cliente existente
     * @param clientId identificador del cliente al que se le va a crear la cuenta
     * @param req DTO con los datos del nuevo usuario, contiene el username y contraseña
     * @return Datos del cliente (no usuario)
     */
    @Override
    public ClientResponseDTO createAccountForClient(Long clientId, CreateAccountRequest req) {
        // Lanzo excepción si no existe el cliente que se le va a crear la cuenta
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("error.client.notFound",null, LocaleContextHolder.getLocale())
                ));
        //Lanzo excepción si el usuario ya tenia una cuenta
        if (client.getUser() != null) {
            throw new BadRequestException(
                    messageSource.getMessage("error.client.account.alreadyExists",null, LocaleContextHolder.getLocale())
            );
        }
        //Creo el cliente con rol 'Client' (uso el método createUser() alojado en esta misma clase)
        client.setUser(createUser(req.username(), req.password(), Set.of("CLIENT")));
        return toDto(client);
    }


    /**
     * Crear usuario a un personal
     * @param req DTO con los datos del usuario, incluido los roles que se le quiere asignar
     * @return los datos del usuario creado
     */
    @Override
    public AppUserResponseDTO createStaff(CreateStaffRequest req) {
        //Si la lista contiene el rol 'Client', lanzo una excepción
        if (req.roles().contains("CLIENT")) {
            throw new BadRequestException(
                    messageSource.getMessage("error.user.role.clientNotAllowed",null, LocaleContextHolder.getLocale())
            );
        }
        // creo el usuario y lo retorno
        return toDto(createUser(req.username(), req.password(), req.roles()));
    }


    /**
     * Método de apoyo para crear usuarios de la aplicación, sin importar el rol.
     * @param username nuevo nombre de usuario
     * @param rawPassword contraseña del usuairo
     * @param roleNames Set con los roles que va a tener el suuario
     * @return el usuario creado
     */
    private AppUser createUser(String username, String rawPassword, Set<String> roleNames) {
        // Los nombres de usuario deben ser únicos
        if (userRepository.existsByUsername(username)) {
            throw new DataIntegrityViolationException(
                    messageSource.getMessage("error.user.username.alreadyExists",null, LocaleContextHolder.getLocale())
            );
        }

        //Todos los roles deben existir en la base de datos
        var roles = roleRepository.findAllById(roleNames);
        if (roles.size() != roleNames.size()) {
            throw new BadRequestException(
                    messageSource.getMessage("error.role.notFound",null, LocaleContextHolder.getLocale())
            );
        }
        //creo el usuario
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEnabled(true);
        user.setRoles(new HashSet<>(roles));
        return userRepository.save(user); // guardo el usuario y lo retorno
    }

    //Mapeo el cliente a su clase DTO
    private ClientResponseDTO toDto(Client client) {
        ClientResponseDTO response = new ClientResponseDTO();
        response.setClient_id(client.getId());
        response.setAddress(client.getAddress());
        response.setName(client.getName());
        response.setPhone_number(client.getPhoneNumber());

        AppUser user = client.getUser();
        response.setUserId(user != null ?user.getId() :null);



        return response;
    }

    //Mapeo el usuario a su clase DTO (evita exponer campos como la contraseña, aunque esta esté cifrada)
    private AppUserResponseDTO toDto(AppUser user){
        return new AppUserResponseDTO(user.getId(),user.getUsername(),user.getEnabled());
    }
}
