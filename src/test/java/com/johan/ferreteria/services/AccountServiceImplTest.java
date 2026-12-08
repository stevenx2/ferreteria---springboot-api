package com.johan.ferreteria.services;


import com.johan.ferreteria.TestcontainersConfiguration;
import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.dto.CreateAccountRequest;
import com.johan.ferreteria.dto.CreateStaffRequest;
import com.johan.ferreteria.dto.RegisterRequest;
import com.johan.ferreteria.entities.Client;
import com.johan.ferreteria.problem.BadRequestException;
import com.johan.ferreteria.problem.ResourceNotFoundException;
import com.johan.ferreteria.repositories.ClientRepo;
import com.johan.ferreteria.security.dto.AppUserResponseDTO;

import static org.assertj.core.api.Assertions.assertThat;

import com.johan.ferreteria.security.entities.AppUser;
import com.johan.ferreteria.security.entities.Role;
import com.johan.ferreteria.security.repositories.AppUserRepository;
import com.johan.ferreteria.security.repositories.RoleRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@Sql(
        scripts = {
                "classpath:testcontainers/clean-data.sql",
                "classpath:testcontainers/data.sql"
        },
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS
)
@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration.class)
public class AccountServiceImplTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private ClientRepo clientRepo;

    @Autowired
    private AppUserRepository userRepository;


    /**
     * test del método ClientResponseDTO register(RegisterRequest req), donde creo un cliente nuevo y su cuenta de usuario
     */
    @Test
    void testClientAccountRegister() {

        RegisterRequest request = new RegisterRequest("usuario123", "contraseña123", "Johan Mendoza", "3232323423", "dirección de ejemplo");

        //La tabla de clientes debe tener 6 registros inicialmente
        assertEquals(6, clientRepo.count());
        //Debe existir inicialmente 4 usuarios
        assertEquals(4, userRepository.count());

        //---------------------------------------------------------------------

        //registro el nuevo usuario del cliente y valido que el objeto retornado no sea nulo
        ClientResponseDTO registered = accountService.register(request);
        assertNotNull(registered);

        //valido los campos del DTO que me retornó el método
        assertEquals("Johan Mendoza", registered.getName());
        assertEquals("3232323423", registered.getPhone_number());
        assertEquals("dirección de ejemplo", registered.getAddress());

        //---------------------------------------------------------------------

        //debe existir 1 registro nuevo tanto en la tabla de clientes como de usuarios
        assertEquals(7, clientRepo.count());
        assertEquals(5, userRepository.count());

        //---------------------------------------------------------------------

        //Obtengo el usuario del cliente y valido que exista
        Optional<AppUser> userOptional = userRepository.findById(registered.getUserId());
        assertTrue(userOptional.isPresent());
        //Valido el los datos del usuario
        AppUser user = userOptional.get();
        assertEquals("usuario123", user.getUsername());
        assertTrue(user.getEnabled());

        //este usuario solo debe tener un rol y debe ser 'CLIENT'
        assertEquals(1, user.getRoles().size());
        assertThat(user.getRoles())
                .extracting(Role::getRoleName)
                .containsExactly("CLIENT");

        //---------------------------------------------------------------------

        //obtengo el Optional del cliente y valido que no sea nulo
        Optional<Client> clientOptional = clientRepo.findById(registered.getClient_id());
        assertNotNull(clientOptional);

        //Valido datos del cliente pero ahora directamente desde la tabla, no desde el objeto retornado por el método (como arriba)
        Client client = clientOptional.get();
        assertEquals("Johan Mendoza", client.getName());
        assertEquals("3232323423", client.getPhoneNumber());
        assertEquals("dirección de ejemplo", client.getAddress());


        /**
         * tanto el usuario que busqué directamente del repositorio de usuario como el que obtengo del
         * repositorio de clientes (mediante el campo user de la clase Client) debe ser el mismo
         */
        assertEquals(client.getUser(), user);
    }


    /**
     * test de todos los casos que pueden lanzar una excepción al crear un cliente y su usuario a la vez
     */
    @Test
    void testExceptionsClientAccountRegister() {
        // Lanza este error porque el username ya existe
        assertThrows(DataIntegrityViolationException.class, () -> accountService.register(new RegisterRequest("admin_master", "contraseña123", "Johan Mendoza", "3232323423", "dirección de ejemplo")));

    }


    /**
     * Test para crear usuario a un cliente existente
     */
    @Test
    void testCreateAccountForClient() {
        // voy a crear un usuario para el cliente ('María Gómez', '+573149871234', 'Calle 50 # 30-15, Bogotá') de la base de datos, su id es el 2

        //Debe existir inicialmente 4 usuarios
        assertEquals(4, userRepository.count());

        //---------------------------------------------------------------------
        // primero valido que este cliente no tenga un usuario
        Optional<Client> maria = clientRepo.findById(2L);
        assertNull(maria.get().getUser());
        //---------------------------------------------------------------------

        // creo el usuario
        CreateAccountRequest request = new CreateAccountRequest("usuario_maria", "contraseña123");
        ClientResponseDTO account = accountService.createAccountForClient(2L, request);
        //---------------------------------------------------------------------
        //valido los campos que me retorna el DTO
        assertEquals("María Gómez", account.getName());
        assertEquals("+573149871234", account.getPhone_number());
        assertEquals("Calle 50 # 30-15, Bogotá", account.getAddress());
        //---------------------------------------------------------------------

        //Obtengo el nuevo usuario de maria y valido que no sea nulo y el valor de sus campos
        maria = clientRepo.findById(2L);
        AppUser mariaUser = maria.get().getUser();
        assertNotNull(mariaUser);
        assertEquals("usuario_maria", mariaUser.getUsername());

        // El usuario debe tener solo el rol de cliente
        assertThat(mariaUser.getRoles())
                .extracting(Role::getRoleName)
                .containsExactly("CLIENT");

        //---------------------------------------------------------------------
        //debe existir un usuario nuevo
        assertEquals(5, userRepository.count());

    }


    /**
     * test de todos los casos que pueden lanzar una excepción al crear un usuario a un cliente
     */
    @Test
    void testExceptionsCreateAccountForClients() {
        // Cuando no existe el cliente al que se quiere crear un usuario
        assertThrows(ResourceNotFoundException.class, () -> accountService.createAccountForClient(9999L, new CreateAccountRequest("usuario_maria", "contraseña123")));

        // Cuando se quiere crear un usuario a un cliente que ya lo tiene
        assertThrows(BadRequestException.class, () -> accountService.createAccountForClient(1L, new CreateAccountRequest("usuario_maria", "contraseña123")));

        // Cuando el nombre de usuario ya existe
        assertThrows(DataIntegrityViolationException.class, () -> accountService.createAccountForClient(2L, new CreateAccountRequest("admin_master", "contraseña123")));
    }

    /**
     * Test para crear un usuario para alguien del personal con un solo rol (EMPLOYEE)
     */
    @Test
    void testCreateStaffWithOneRole() {

        //inicialmente existen 4 usuarios
        assertEquals(4, userRepository.count());

        // Guardo el nuevo personal y valido los campos del DTO retornado
        CreateStaffRequest request = new CreateStaffRequest("staff_user", "contra12345", Set.of("EMPLOYEE"));
        AppUserResponseDTO employee = accountService.createStaff(request);
        assertEquals("staff_user", employee.username());
        assertTrue(employee.enabled());

        //obtengo el usuario directamente de su repositorio para validar el rol
        Optional<AppUser> userOptional = userRepository.findById(employee.id());
        assertTrue(userOptional.isPresent());
        AppUser user = userOptional.get();

        //Este usuario debe tener el rol 'EMPLOYEE'
        assertThat(user.getRoles())
                .extracting(Role::getRoleName)
                .containsExactly("EMPLOYEE");

        //debe existir un usuario mas al registrar el nuevo
        assertEquals(5, userRepository.count());


    }

    /**
     * Test para crear un personal con 2 roles
     */
    @Test
    void testCreateStaffWithTwoRoles() {
        //inicialmente existen 4 usuarios
        assertEquals(4, userRepository.count());

        // Guardo el nuevo personal y valido los campos del DTO retornado
        CreateStaffRequest request = new CreateStaffRequest("staff_user", "contra12345", Set.of("EMPLOYEE", "ADMIN"));
        AppUserResponseDTO staff = accountService.createStaff(request);
        assertEquals(5, staff.id());
        assertEquals("staff_user", staff.username());
        assertTrue(staff.enabled());

        //obtengo el usuario directamente de su repositorio para validar el rol
        Optional<AppUser> userOptional = userRepository.findById(staff.id());
        assertTrue(userOptional.isPresent());
        AppUser user = userOptional.get();

        //el usuario debe tener exactamente esos dos roles
        assertThat(user.getRoles())
                .extracting(Role::getRoleName)
                .containsExactlyInAnyOrder("EMPLOYEE", "ADMIN");


        //debe existir un usuario mas al registrar el nuevo
        assertEquals(5, userRepository.count());
    }


    /**
     * Test donde valido los casos que crear un personal puede lanzar una excepción
     */
    @Test
    void testExceptionsCreateStaff() {
        // Debe lanzar este error cuando quiero crear un personal que tenga el rol 'CLIENT'
        assertThrows(BadRequestException.class, () -> accountService.createStaff(new CreateStaffRequest("staff_user", "contra12345", Set.of("CLIENT", "ADMIN"))));

        // cuando quiero crear un usuario pero el username ya existe
        assertThrows(DataIntegrityViolationException.class, () -> accountService.createStaff(new CreateStaffRequest("admin_master", "contra12345", Set.of("ADMIN"))));

        //cuando le quiero asignar un rol que no existe
        assertThrows(BadRequestException.class, () -> accountService.createStaff(new CreateStaffRequest("staff_user", "contra12345", Set.of("ADMIN","vdvdvd"))));
    }
}
