package com.johan.ferreteria.services;

import com.johan.ferreteria.entities.Client;
import com.johan.ferreteria.repositories.ClientRepo;
import com.johan.ferreteria.security.entities.AppUser;
import com.johan.ferreteria.security.repositories.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.johan.ferreteria.dto.ClientRequestDTO;
import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.problem.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.context.annotation.Import;
import com.johan.ferreteria.TestcontainersConfiguration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;

/**
 *
 * ClientServiceTests
 * Tests del servicio de clientes
 */
@Sql(
        scripts = {
                "classpath:testcontainers/clean-data.sql",
                "classpath:testcontainers/data.sql"
        },
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS
)
@SpringBootTest
@Transactional
@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
@Import(TestcontainersConfiguration.class)
public class ClientServiceTests {


    @Autowired
    private ClientService clientService;

    @Autowired
    private ClientRepo clientRepo;




    @Test
    void testFindAll() {

        List<ClientResponseDTO> all = clientService.findAll();

        assertEquals(6, all.size());
        all.forEach(System.out::println);
    }

    @Test
    void testFindAllByPage() {

        Pageable pageable = PageRequest.of(0, 3);

        Page<ClientResponseDTO> result = clientService.findAllByPage(pageable);

        List<ClientResponseDTO> content = result.getContent();
        assertEquals(3, content.size());
        assertTrue(result.isFirst());

    }


    /**
     * test para buscar un cliente por su nombre de usuario
     */
    @Test
    void testFindByUsername() {
        ClientResponseDTO client = clientService.findByUsername("carlos_cliente");

        assertNotNull(client);
        assertEquals("Carlos Pérez", client.getName());
        assertEquals("+573123456789", client.getPhone_number());
        assertEquals("Transversal 54 # 70-20, Medellín", client.getAddress());
    }


    /**
     * tests de todos los casos en el que el método de buscar cliente por nombre de usuario puede dar error
     */
    @Sql(value = "classpath:testcontainers/insert-inactive-client-and-user.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Test
    void testFindUsernameThrowsException() {
        //Si el usuario NO existe debe lanzar una excepción
        assertThrows(ResourceNotFoundException.class, () -> clientService.findByUsername("dsdsfefefd"));

        //Si el usuario existe, pero no es un cliente, se debe lanzar una excepción
        assertThrows(ResourceNotFoundException.class, () -> clientService.findByUsername("admin_master"));

        //---------------------------------------------------------------------------------------------------

        /**
         * En este caso valido que se lanze la excepción ResourceNotFoundException en caso de que un cliente exista pero
         * esté inactivo
         */

        //Primero valido que el cliente esté inactivo, realizando su llamada desde el repositorio
        Optional<Client> clientOptional = clientRepo.findByUser_username("marco_cliente");
        assertTrue(clientOptional.isPresent());
        assertFalse(clientOptional.get().getActive());

        /**
         * por último intento buscar el cliente con su nombre de usuario en el servicio. Al estar inactivo, debe lanzar la
         * excepción
         */
        assertThrows(ResourceNotFoundException.class,()-> clientService.findByUsername("marco_cliente"));

    }




    @Test
    void testSave() {
        ClientRequestDTO client = new ClientRequestDTO("Pepe", "3233232323", "Buenaventura #23-45");

        ClientResponseDTO saved = clientService.save(client);

        assertEquals(7, clientRepo.count());
        assertEquals("Pepe", saved.getName());
        assertEquals("3233232323", saved.getPhone_number());
        assertEquals("Buenaventura #23-45", saved.getAddress());

    }


    @Test
    void testFindById() {
        ClientResponseDTO found = clientService.findById(1L);

        assertNotNull(found);
        assertEquals("Carlos Pérez", found.getName());

        //Buscar un cliente por un id que no está asignado a ninguno lanza una excepción de tipo ResourceNotFoundException
        assertThrows(ResourceNotFoundException.class, () -> clientService.findById(9999L));
    }


    /**
     * test en caso de buscar cliente inactivo
     */
    @Test
    @Sql(value = "classpath:testcontainers/insert-inactive-client.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    // este script inserta un cliente inactivo (id 7)
    void testFindByIdInactiveClient() {
        // valido que ahora hay 7 registros
        assertEquals(7, clientRepo.count());

        //Debe lanzar esta excepción, porque aunque existe (en la base de datos), está inactivo.
        assertThrows(ResourceNotFoundException.class, () -> clientService.findById(7L));
    }


    @Test
    void testUpdate() {

        //Primero valido su nombre antes de actualizarlo
        ClientResponseDTO found = clientService.findById(1L);
        assertEquals("Carlos Pérez", found.getName());

        //Creo el DTO para cambiar los datos del cliente. Solo quiero cambiar el nombre
        ClientRequestDTO requestDTO = new ClientRequestDTO("Carlos Córdoba", found.getPhone_number(),
                found.getAddress());

        //Valido que el mismo cliente (id 1) ahora tiene el nuevo nombre
        ClientResponseDTO updated = clientService.update(1L, requestDTO);
        assertEquals(1L, updated.getClient_id());
        assertEquals("Carlos Córdoba", updated.getName());

        //Lanza excepción si intento actualizar cliente cuyo id no existe en la base de datos
        assertThrows(ResourceNotFoundException.class, () -> clientService.update(999L, requestDTO));

    }


    /**
     * test cuando se quiere actualizar un cliente inactivo
     */
    @Sql(value = "classpath:testcontainers/insert-inactive-client.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    // este script inserta un cliente inactivo (id 7)
    @Test
    void testUpdateInactiveClient() {

        // valido que ahora hay 7 registros
        assertEquals(7, clientRepo.count());

        //Intento actualizar un cliente inactivo, pero debe lanzar una excepción (un cliente inactivo, es, en efecto, un cliente que 'no existe')
        assertThrows(ResourceNotFoundException.class, () ->
                clientService.update(7L, new ClientRequestDTO("Nuevo nombre", "3333333333",
                        "dirección de ejemplo")
                ));
    }

    /**
     * test para encontrar clientes que contengan la cadena dada en su nombre
     */
    @Test
    @Sql(value = "classpath:testcontainers/insert-inactive-client.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    // este script inserta un cliente inactivo llamado Carlos  Palacios
    void testFindByNameContaining() {

        // valido que se insertó el registro de Carlos  Palacios
        assertEquals(7, clientRepo.count());
        /**
         * hay 2 registros que tienen la cadena en su nombre: Carlos Pérez y Carlos  Palacios, pero como este último está
         * inactivo, solo de debe obtener uno
         */
        List<ClientResponseDTO> byNameContaining = clientService.findByNameContaining("Carlos");
        assertNotNull(byNameContaining);

        // verifico que solo hay 1 registros y su nombre
        assertEquals(1, byNameContaining.size());
        assertEquals("Carlos Pérez", byNameContaining.getFirst().getName());
    }


    /**
     * test para cambiar el estado a un cliente a 'activo', pero no al usuario
     */
    @Sql(value = "classpath:testcontainers/insert-inactive-client-and-user.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Test
    void testActivateClient() {

        //Verifico que el cliente no está activo antes de cambiar su estado
        Optional<Client> clientOptional = clientRepo.findById(7L);
        assertTrue(clientOptional.isPresent());
        Client client = clientOptional.get();
        assertFalse(client.getActive()); // cliente debe estar inactivo
        assertFalse(client.getUser().getEnabled()); // usuario debe estar inactivo

        clientService.activate(7L, false);

        Optional<Client> clientOptional2 = clientRepo.findById(7L);
        assertTrue(clientOptional2.isPresent());
        Client client2 = clientOptional.get();
        assertTrue(client2.getActive()); // el cliente ahora debe estar activo
        assertFalse(client2.getUser().getEnabled()); // el usuario debe seguir inactivo


    }


    /**
     * test para activar cliente y su usuario a la vez.
     */
    @Test
    @Sql(value = "classpath:testcontainers/insert-inactive-client-and-user.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void testActivateClientAndUser() {
        //Verifico que el cliente no está activo antes de cambiar su estado
        Optional<Client> clientOptional = clientRepo.findById(7L);
        assertTrue(clientOptional.isPresent());
        Client client = clientOptional.get();
        assertFalse(client.getActive()); // cliente debe estar inactivo
        assertFalse(client.getUser().getEnabled()); // usuario debe estar inactivo

        clientService.activate(7L, true);

        Optional<Client> clientOptional2 = clientRepo.findById(7L);
        assertTrue(clientOptional2.isPresent());
        Client client2 = clientOptional.get();
        assertTrue(client2.getActive()); // el cliente ahora debe estar activo
        assertTrue(client2.getUser().getEnabled()); // el usuario también debe estar activo
    }


    /**
     * test para validar la deshabilitación de un cliente y su usuario
     */
    @Test
    void testDeactivateClient(){

        Optional<Client> optional = clientRepo.findById(1L);
        Client client = optional.get();
        //Cliente y usuario están habilitados inicialmente
        assertTrue(client.getActive());
        assertTrue(client.getUser().getEnabled());

        clientService.deactivate(1L);

        Optional<Client> optionalAfter = clientRepo.findById(1L);
        Client clientAfter = optionalAfter.get();
        //ahora tanto cliente como usuario están deshabilitados
        assertFalse(clientAfter.getActive());
        assertFalse(clientAfter.getUser().getEnabled());

    }

    /**
     * tests de las excepciones que se pueden dar al activar un cliente
     */
    @Test
    void testActivateClientExceptions() {
        //si el cliente no existe
        assertThrows(ResourceNotFoundException.class, () -> clientService.activate(9999L, false));
    }


}