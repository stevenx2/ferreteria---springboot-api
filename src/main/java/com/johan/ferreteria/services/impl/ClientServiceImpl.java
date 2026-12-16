package com.johan.ferreteria.services.impl;

import java.util.List;
import java.util.stream.StreamSupport;

import com.johan.ferreteria.problem.BadRequestException;
import com.johan.ferreteria.security.entities.AppUser;
import com.johan.ferreteria.security.repositories.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.johan.ferreteria.dto.ClientRequestDTO;
import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.entities.Client;
import com.johan.ferreteria.repositories.ClientRepo;
import com.johan.ferreteria.services.ClientService;
import com.johan.ferreteria.problem.ResourceNotFoundException;

/**
 *
 * ClientServiceImpl
 * Servicio de los clientes
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepo clientRepo;
    private final MessageSource messageSource;
    private final AppUserRepository appUserRepository;

    @Transactional(readOnly = true)
    @Override
    public List<ClientResponseDTO> findAll() {
        return clientRepo.findAll()
                .stream()
                .filter(Client::getActive)
                .map(this::mapEntityToResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ClientResponseDTO> findAllByPage(Pageable pageable) {
        return clientRepo.findByActiveTrue(pageable)
                .map(this::mapEntityToResponseDto);
    }

    @Override
    public ClientResponseDTO save(ClientRequestDTO client) {

        /**
         * Creo el cliente con los datos del DTO
         */
        Client toSave = new Client();
        toSave.setName(client.getName());
        toSave.setPhoneNumber(client.getPhone_number());
        toSave.setAddress(client.getAddress());

        // guarda al cliente
        Client saved = clientRepo.save(toSave);

        /**
         * mapeo el Client a ClientResponseDto usando el método de la interfaz
         * ClientService (la que está implementando esta clase)
         */
        return mapEntityToResponseDto(saved);
    }

    @Override
    public ClientResponseDTO update(Long id, ClientRequestDTO client) {

        Client found = clientRepo.findById(id).orElseThrow(
                () -> new ResourceNotFoundException(messageSource.getMessage("resource.notfound", new Object[]{id},
                        LocaleContextHolder.getLocale())));

        //Valido que se quiera actualizar un cliente activo
        isClientActive(found, null);

        found.setAddress(client.getAddress());
        found.setName(client.getName());
        found.setPhoneNumber(client.getPhone_number());

        Client saved = clientRepo.save(found);
        return mapEntityToResponseDto(saved);
    }

    @Override
    public ClientResponseDTO findById(Long id) {

        Client found = clientRepo.findById(id).orElseThrow(
                () -> new ResourceNotFoundException(messageSource.getMessage("resource.notfound", new Object[]{id},
                        LocaleContextHolder.getLocale())));


        isClientActive(found, null);

        return mapEntityToResponseDto(found);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClientResponseDTO> findByNameContaining(String name) {
        return StreamSupport
                .stream(clientRepo.findByNameContaining(name).spliterator(), false)
                .filter(Client::getActive)
                .map(this::mapEntityToResponseDto)
                .toList();

    }


    /**
     * Busco el cliente por su nombre de usuario. Este método es útil para permitir que un cliente solo pueda buscarse
     * a si mismo y no comprometer la seguridad de los demás clientes
     *
     * @param username el nombre de usuario del cliente
     * @return objeto que representa al Cliente, junto con datos como su teléfono,dirección y nombre
     */
    @Transactional(readOnly = true)
    @Override
    public ClientResponseDTO findByUsername(String username) {
        Client client = clientRepo.findByUser_username(username)
                .orElseThrow(
                        () -> new ResourceNotFoundException(messageSource.getMessage("client.notFound", null,
                                LocaleContextHolder.getLocale())));

        isClientActive(client, null);

        return this.mapEntityToResponseDto(client);
    }


    /**
     * cambia el estado a inactivo a un cliente. este método también inhabilita el usuario
     * @param id identificador del cliente
     */
    @Override
    public void deactivate(Long id) {
        changeClientStatus(id,false,false);

    }


    /**
     * cambia el estado a activo a un cliente
     * @param id identificador del cliente
     * @param activateUser true si también se quiere activar el usuario del cliente
     */
    @Override
    public void activate(Long id, boolean activateUser) {
        changeClientStatus(id,true,activateUser);
    }


    /**
     * Cambia el estado de un cliente. Es idempotente: si ya está en ese estado, no lanza error.
     *
     * @param id             identificador del cliente
     * @param targetActive   nuevo estado del cliente
     * @param reactivateUser si es true y targetActive también lo es, se habilita además el usuario del cliente.
     *                       Al desactivar, el usuario siempre se deshabilita.
     */
    private void changeClientStatus(Long id, boolean targetActive, boolean reactivateUser) {
        //busco el cliente en la base de datos
        Client client = clientRepo.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(messageSource.getMessage("client.notFound", null,
                                LocaleContextHolder.getLocale())));

        //cambio el estado
        client.setActive(targetActive);

        AppUser user = client.getUser();
        if (user != null) {
            if (!targetActive) {
                user.setEnabled(false); // desactivo el cliente y su usuario.
                // activo el usuario de este cliente si reactivateUser es true
            } else if (reactivateUser) {
                user.setEnabled(true); //
            }
        }
    }

    /**
     * Valida que un cliente esté activo antes devolverlo como respuesta de una petición. Lanza excepción en caso de no estar
     * activo
     *
     * @param client el cliente que se va a validar
     * @param msg    mensaje de error de la excepción en caso de que el cliente esté inactivo. Si el mensaje es nulo, se usa el mensaje por defecto
     */
    private void isClientActive(Client client, String msg) {

        if (!client.getActive()) {
            String finalMsg = msg == null
                    ? messageSource.getMessage("error.client.inactive", new Object[]{client.getId()}, LocaleContextHolder.getLocale())
                    : msg;

            throw new ResourceNotFoundException(
                    finalMsg
            );
        }

    }
}
