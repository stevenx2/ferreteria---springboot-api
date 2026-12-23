package com.johan.ferreteria.controllers;

import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.dto.CreateAccountRequest;
import com.johan.ferreteria.dto.CreateStaffRequest;
import com.johan.ferreteria.dto.RegisterRequest;
import com.johan.ferreteria.security.dto.AppUserResponseDTO;
import com.johan.ferreteria.services.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

import static org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder.on;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * Registrar un nuevo cliente y su cuenta de usuario (cualquiera puede hacerlo)
     */
    @PostMapping("/auth/register")
    public ResponseEntity<ClientResponseDTO> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.register(req));
    }

    /**
     * crear usuario para un cliente existente. solo empleados y administradores tiene acceso
     *
     * @param id  identificador del cliente
     * @param req Objeto con los datos del nuevo usuaro
     * @return datos del cliente al que se le creó el usuario (también incluye el identificador del usuario creado)
     */
    @PostMapping("/clients/{id}/account")
    public ResponseEntity<ClientResponseDTO> createAccount(
            @PathVariable("id") Long id, @Valid @RequestBody CreateAccountRequest req) {

        ClientResponseDTO client = accountService.createAccountForClient(id, req);



        //creo la url donde está localizado el usuario creado
        URI uri = MvcUriComponentsBuilder
                .fromMethodCall(on(UsersController.class).findById(client.getUserId()))
                .build().toUri();

        return ResponseEntity.created(uri).body(client);
    }


    /**
     * crear una cuenta a un personal. solo usuarios 'ADMIN' tienen acceso
     * @param req los datos del nuevo usuario
     */
    @PostMapping("/users")
    public ResponseEntity<AppUserResponseDTO> createStaff(@Valid @RequestBody CreateStaffRequest req) {

        AppUserResponseDTO created = accountService.createStaff(req);

        //creo la url donde está localizado el usuario creado
        URI uri = MvcUriComponentsBuilder
                .fromMethodCall(on(UsersController.class).findById(created.id()))
                .build().toUri();



        return ResponseEntity.created(uri).body(created);
    }
}