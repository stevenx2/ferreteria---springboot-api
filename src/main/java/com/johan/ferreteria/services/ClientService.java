package com.johan.ferreteria.services;

import java.util.List;

import com.johan.ferreteria.security.entities.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.johan.ferreteria.dto.ClientRequestDTO;
import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.entities.Client;

/**
 * 
 * ClientService
 * Firma de métodos para el servicio de clientes
 */
public interface ClientService {



    /**
     * @param client
     * @return
     * Método para usarse en las implementaciones del servicio. Mapea el objeto que viene de la base de datos a un DTO de respuesta.
     * Actualmente el DTO tiene los mismos campos que la clase entidad, pero lo hago de esta manera por si quiero exponer menos datos en 
     * la la clase ClientResponseDTO
     */
    default ClientResponseDTO mapEntityToResponseDto(Client client) {
        ClientResponseDTO response = new ClientResponseDTO();
        response.setClient_id(client.getId());
        response.setAddress(client.getAddress());
        response.setName(client.getName());
        response.setPhone_number(client.getPhoneNumber());

        AppUser user = client.getUser();
        response.setUserId(user != null ? user.getId() :null);
        return response;
    }


    

    List<ClientResponseDTO> findAll();

    Page<ClientResponseDTO> findAllByPage(Pageable pageable);

    ClientResponseDTO save(ClientRequestDTO client);

    ClientResponseDTO update(Long id, ClientRequestDTO client);


    ClientResponseDTO findById(Long id);

    //Buscar un cliente mediante su nombre de usuario
    ClientResponseDTO findByUsername(String username);

    //Retorna lista de los clientes que tengan la cadena dada en su nombre, no importa si es una sola letra.
    List<ClientResponseDTO> findByNameContaining(String name);

    //desactiva un cleinte
    void deactivate(Long id);

    void activate(Long id, boolean activateUser);


}
