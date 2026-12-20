package com.johan.ferreteria.controllers;

import com.johan.ferreteria.dto.ClientRequestDTO;
import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.services.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * controlador de los clientes
 */
@RestController
@RequestMapping("/v1/clients")
@RequiredArgsConstructor
public class ClientsController {

    private final ClientService clientService;

    /**
     * devuelve todos los clientes.
     * Solo los usuarios con rol 'ADMIN' y 'EMPLOYEE' pueden aceder a todos ellos.
     * Se le deniega el acceso a los usuarios con rol 'CLIENT'
     *
     */
    @GetMapping
    public ResponseEntity<Page<ClientResponseDTO>> findAll(
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    ) {

        return ResponseEntity.ok(clientService.findAllByPage(pageable));
    }


    /**
     * Método para encontrar un cliente mediante su id. Solo usuarios con roles
     * 'EMPLOYEE' o 'ADMIN' pueden realizar esta petición
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClientResponseDTO> findById(
            @PathVariable("id") Long id
    ) {

        return ResponseEntity.ok(clientService.findById(id));

    }


    /**
     * Obtener el perfíl (clase Client) del usuario actual. solo un usuario con rol 'CLIENT' tiene acceso
     */
    @GetMapping("/me")
    public ResponseEntity<ClientResponseDTO> getMyProfile(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(clientService.findByUsername(username));

    }


    /**
     * Método para usuarios con roles 'EMPLOYEE' y 'ADMIN' para actualizar cualquier cliente mediante su id
     *
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClientResponseDTO> updateById(
            @PathVariable("id") Long id,
            @Valid @RequestBody ClientRequestDTO request
    ) {

        ClientResponseDTO updated = clientService.update(id, request);

        return ResponseEntity.ok(updated);
    }

    

    /**
     * Método del cliente para actualizar su perfíl. solo usuarios con rol 'CLIENT' puede hacer la petición
     *
     */
    @PutMapping("/me")
    public ResponseEntity<ClientResponseDTO> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody ClientRequestDTO request

    ) {

        //obtengo el nombre del usuario logueado y encuentro su perfíl (objeto ClientResponseDTO)
        String username = authentication.getName();
        ClientResponseDTO client = clientService.findByUsername(username);

        //actualizo al cliente
        ClientResponseDTO updated = clientService.update(client.getClient_id(), request);

        return ResponseEntity.ok(updated);
    }


    /**
     * activar un cliente. solo usuarios con rol 'ADMIN'
     * @param id identificador del cliente
     * @param reactivateUser parámetro de la url, si es true, se activa también el usuario del cliente
     */
    @PostMapping("/{id}/activate")
    public ResponseEntity<?> activateClient(
            @PathVariable("id") Long id,
            @RequestParam(defaultValue = "false") boolean reactivateUser
    ){

        clientService.activate(id,reactivateUser);

        return ResponseEntity.noContent().build();
    }


    /**
     * reactivar cliente. solo usuarios con rol 'ADMIN'
     * @param id identificador del cliente a reactivar
     */
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateClient(@PathVariable("id") Long id) {
        clientService.deactivate(id);
        return ResponseEntity.noContent().build();
    }


    /**
     * guardar un nuevo cliente.
     * permitido solo para usuarios con rol 'ADMIN' y  'EMPLOYEE'
     * @param request los datos del cliente
     */
    @PostMapping
    public ResponseEntity<ClientResponseDTO> save(
            @Valid @RequestBody ClientRequestDTO request
    ){

        ClientResponseDTO saved = clientService.save(request);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getClient_id())
                .toUri();

        return ResponseEntity.created(uri).body(saved);

    }


}
