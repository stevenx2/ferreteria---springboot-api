package com.johan.ferreteria.controllers;


import com.johan.ferreteria.dto.ClientRequestDTO;
import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.problem.ResourceNotFoundException;
import com.johan.ferreteria.security.SecurityConfig;
import com.johan.ferreteria.services.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * tests del controlador de clientes
 */
@WebMvcTest(ClientsController.class)
@Import(SecurityConfig.class)
public class ClientsControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClientService clientService;

    @Autowired
    private ObjectMapper objectMapper;

    private List<ClientResponseDTO> clientsList;


    @BeforeEach
    void setUp(){
        clientsList = List.of(
                new ClientResponseDTO(1L,"client1","1111111111","address1",1),
                new ClientResponseDTO(2L,"client2","2222222222","address2",null),
                new ClientResponseDTO(3L,"client3","3333333333","address3",3),
                new ClientResponseDTO(4L,"client4","4444444444","address4",4)
        );
    }

    // Comprueba que solo ADMIN y EMPLOYEE pueden listar clientes y que CLIENT recibe 403 (findAll())
    @ParameterizedTest
    @CsvSource({"ADMIN,200", "EMPLOYEE,200", "CLIENT,403"})
    void findAll_respectsRoles(String role, int expectedStatus) throws Exception {
        given(clientService.findAllByPage(any()))
                .willReturn(new PageImpl<>(clientsList, PageRequest.of(0, 10), clientsList.size()));

        mockMvc.perform(get("/v1/clients").with(user("test").roles(role)))
                .andExpect(status().is(expectedStatus));
    }


    // Comprueba que una petición sin credenciales recibe 401 (findAll())
    @Test
    void findAll_withoutCredentialsReturns401() throws Exception {
        mockMvc.perform(get("/v1/clients"))
                .andExpect(status().isUnauthorized());
    }


    // Comprueba que el JSON devuelto contiene la página que entrega el servicio
    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void findAll_returnsThePage() throws Exception {
        given(clientService.findAllByPage(any()))
                .willReturn(new PageImpl<>(clientsList, PageRequest.of(0, 10), 30));

        mockMvc.perform(get("/v1/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", contains("client1", "client2", "client3", "client4")))
                .andExpect(jsonPath("$.content[0].client_id").value(1))
                .andExpect(jsonPath("$..totalElements").value(30));
    }


    // Comprueba que, sin parámetros en la URL, el servicio recibe página de tamaño 10 ordenada por name ascendente (pageable por defecto)
    @Test
    @WithMockUser(roles = "ADMIN")
    void findAll_usesDefaultPageable() throws Exception {
        given(clientService.findAllByPage(any())).willReturn(Page.empty());

        mockMvc.perform(get("/v1/clients")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(clientService).findAllByPage(captor.capture());

        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getSort().getOrderFor("name").getDirection())
                .isEqualTo(Sort.Direction.ASC);
    }



    // Comprueba que solo ADMIN y EMPLOYEE pueden consultar un cliente y que CLIENT recibe 403
    @ParameterizedTest
    @CsvSource({"ADMIN,200", "EMPLOYEE,200", "CLIENT,403"})
    void findById_respectsRoles(String role, int expectedStatus) throws Exception {
        given(clientService.findById(1L)).willReturn(clientsList.get(0));

        mockMvc.perform(get("/v1/clients/1").with(user("test").roles(role)))
                .andExpect(status().is(expectedStatus));
    }

    // Comprueba que devuelve el cliente que entrega el servicio y que el id de la URL llega al servicio
    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void findById_returnsTheClient() throws Exception {
        given(clientService.findById(1L)).willReturn(clientsList.get(0));

        mockMvc.perform(get("/v1/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.client_id").value(1))
                .andExpect(jsonPath("$.name").value("client1"));

        verify(clientService).findById(1L);
    }

    // Comprueba que si el cliente no existe, la ResourceNotFoundException del servicio se convierte en un 404 con su mensaje
    @Test
    @WithMockUser(roles = "ADMIN")
    void findById_unknownClientReturns404() throws Exception {
        given(clientService.findById(99L))
                .willThrow(new ResourceNotFoundException("Client not found"));

        mockMvc.perform(get("/v1/clients/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Client not found"));
    }


    // Comprueba que solo CLIENT puede consultar su perfil y que EMPLOYEE y ADMIN reciben 403
    @ParameterizedTest
    @CsvSource({"CLIENT,200", "EMPLOYEE,403", "ADMIN,403"})
    void getMyProfile_respectsRoles(String role, int expectedStatus) throws Exception {
        given(clientService.findByUsername(any())).willReturn(clientsList.get(0));

        mockMvc.perform(get("/v1/clients/me").with(user("test").roles(role)))
                .andExpect(status().is(expectedStatus));
    }



    // Comprueba que el servicio recibe el username del usuario autenticado y que se devuelve su perfil
    @Test
    @WithMockUser(username = "carlos_cliente", roles = "CLIENT")
    void getMyProfile_returnsTheProfileOfTheAuthenticatedUser() throws Exception {
        given(clientService.findByUsername("carlos_cliente")).willReturn(clientsList.get(0));

        mockMvc.perform(get("/v1/clients/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.client_id").value(1))
                .andExpect(jsonPath("$.name").value("client1"));

        verify(clientService).findByUsername("carlos_cliente");
    }


    // Comprueba que solo ADMIN y EMPLOYEE pueden actualizar un cliente por id y que CLIENT recibe 403
    @ParameterizedTest
    @CsvSource({"ADMIN,200", "EMPLOYEE,200", "CLIENT,403"})
    void updateById_respectsRoles(String role, int expectedStatus) throws Exception {
        ClientResponseDTO client = clientsList.get(0);
        given(clientService.update(eq(client.getClient_id()), any(ClientRequestDTO.class))).willReturn(client);

        mockMvc.perform(put("/v1/clients/{id}", client.getClient_id())
                        .with(user("test").roles(role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyOf(client)))
                .andExpect(status().is(expectedStatus));
    }



    // Comprueba que el id de la URL y los datos del body llegan al servicio y que se devuelve el cliente actualizado
    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateById_passesIdAndBodyToTheService() throws Exception {
        ClientResponseDTO client = clientsList.get(2);   // client3
        given(clientService.update(eq(client.getClient_id()), any(ClientRequestDTO.class))).willReturn(client);

        mockMvc.perform(put("/v1/clients/{id}", client.getClient_id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyOf(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.client_id").value(client.getClient_id()))
                .andExpect(jsonPath("$.name").value(client.getName()));

        ArgumentCaptor<ClientRequestDTO> captor = ArgumentCaptor.forClass(ClientRequestDTO.class);
        verify(clientService).update(eq(client.getClient_id()), captor.capture());

        assertThat(captor.getValue().getName()).isEqualTo(client.getName());
        assertThat(captor.getValue().getPhone_number()).isEqualTo(client.getPhone_number());
        assertThat(captor.getValue().getAddress()).isEqualTo(client.getAddress());
    }



    // Comprueba que un body que incumple las validaciones de ClientRequestDTO recibe 400 y que el servicio no se llama
    @ParameterizedTest
    @CsvSource({
            "'',3001234567,Calle 1",       // name vacío
            "A,3001234567,Calle 1",        // name con menos de 2 caracteres
            "Nuevo Nombre,123,Calle 1",    // phone_number sin 10 dígitos
            "Nuevo Nombre,'',Calle 1"      // phone_number vacío
    })
    @WithMockUser(roles = "ADMIN")
    void updateById_invalidBodyReturns400(String name, String phone, String address) throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("name", name, "phone_number", phone, "address", address));

        mockMvc.perform(put("/v1/clients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clientService);
    }



    // Comprueba que solo CLIENT puede actualizar su perfil y que EMPLOYEE y ADMIN reciben 403
    @ParameterizedTest
    @CsvSource({"CLIENT,200", "EMPLOYEE,403", "ADMIN,403"})
    void updateMyProfile_respectsRoles(String role, int expectedStatus) throws Exception {
        ClientResponseDTO client = clientsList.get(0);
        given(clientService.findByUsername(any())).willReturn(client);
        given(clientService.update(eq(client.getClient_id()), any(ClientRequestDTO.class))).willReturn(client);

        mockMvc.perform(put("/v1/clients/me")
                        .with(user("test").roles(role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyOf(client)))
                .andExpect(status().is(expectedStatus));
    }


    // Comprueba que se actualiza el perfil del usuario autenticado: el id sale de su perfil y los datos, del body
    @Test
    @WithMockUser(username = "marco_cliente", roles = "CLIENT")
    void updateMyProfile_updatesTheProfileOfTheAuthenticatedUser() throws Exception {
        ClientResponseDTO profile = clientsList.get(2);   // perfil del usuario autenticado (client3, id 3)
        ClientResponseDTO newData = clientsList.get(3);   // datos nuevos que envía en el body (client4)

        given(clientService.findByUsername("marco_cliente")).willReturn(profile);
        given(clientService.update(eq(profile.getClient_id()), any(ClientRequestDTO.class))).willReturn(newData);

        mockMvc.perform(put("/v1/clients/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyOf(newData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(newData.getName()));

        // se actualizó el cliente del perfil (id 3) con los datos del body
        ArgumentCaptor<ClientRequestDTO> captor = ArgumentCaptor.forClass(ClientRequestDTO.class);
        verify(clientService).update(eq(profile.getClient_id()), captor.capture());

        assertThat(captor.getValue().getName()).isEqualTo(newData.getName());
        assertThat(captor.getValue().getPhone_number()).isEqualTo(newData.getPhone_number());
        assertThat(captor.getValue().getAddress()).isEqualTo(newData.getAddress());
    }


    // Comprueba que @Valid se aplica en este endpoint: un body inválido recibe 400 y el servicio no se llama
    @Test
    @WithMockUser(roles = "CLIENT")
    void updateMyProfile_invalidBodyReturns400() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("name", "", "phone_number", "123", "address", "Calle 1"));

        mockMvc.perform(put("/v1/clients/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clientService);
    }



    // Comprueba que solo ADMIN puede activar y desactivar clientes y que EMPLOYEE y CLIENT reciben 403
    @ParameterizedTest
    @CsvSource({
            "activate,ADMIN,204", "activate,EMPLOYEE,403", "activate,CLIENT,403",
            "deactivate,ADMIN,204", "deactivate,EMPLOYEE,403", "deactivate,CLIENT,403"
    })
    void changeStatus_respectsRoles(String action, String role, int expectedStatus) throws Exception {
        mockMvc.perform(post("/v1/clients/1/{action}", action)
                        .with(user("test").roles(role)))
                .andExpect(status().is(expectedStatus));
    }

    // Comprueba que activate recibe el id de la URL y que reactivateUser vale false por defecto y true cuando se envía
    @ParameterizedTest
    @CsvSource({
            "/v1/clients/1/activate,false",
            "/v1/clients/1/activate?reactivateUser=false,false",
            "/v1/clients/1/activate?reactivateUser=true,true"
    })
    @WithMockUser(roles = "ADMIN")
    void activate_passesIdAndReactivateUserToTheService(String url, boolean expectedReactivateUser) throws Exception {
        mockMvc.perform(post(url))
                .andExpect(status().isNoContent());

        verify(clientService).activate(1L, expectedReactivateUser);
    }

    // Comprueba que deactivate recibe el id de la URL
    @Test
    @WithMockUser(roles = "ADMIN")
    void deactivate_passesTheIdToTheService() throws Exception {
        mockMvc.perform(post("/v1/clients/5/deactivate"))
                .andExpect(status().isNoContent());

        verify(clientService).deactivate(5L);
    }


    // Comprueba que solo ADMIN y EMPLOYEE pueden crear clientes y que CLIENT recibe 403
    @ParameterizedTest
    @CsvSource({"ADMIN,201", "EMPLOYEE,201", "CLIENT,403"})
    void save_respectsRoles(String role, int expectedStatus) throws Exception {
        ClientResponseDTO client = clientsList.get(0);
        given(clientService.save(any(ClientRequestDTO.class))).willReturn(client);

        mockMvc.perform(post("/v1/clients")
                        .with(user("test").roles(role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyOf(client)))
                .andExpect(status().is(expectedStatus));
    }

    // Comprueba que devuelve 201 con el cliente guardado, que Location apunta a su id y que los datos del body llegan al servicio
    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void save_returnsCreatedWithLocationAndPassesTheBodyToTheService() throws Exception {
        ClientResponseDTO client = clientsList.get(2);   // client3, id 3
        given(clientService.save(any(ClientRequestDTO.class))).willReturn(client);

        mockMvc.perform(post("/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyOf(client)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/v1/clients/" + client.getClient_id())))
                .andExpect(jsonPath("$.client_id").value(client.getClient_id()))
                .andExpect(jsonPath("$.name").value(client.getName()));

        ArgumentCaptor<ClientRequestDTO> captor = ArgumentCaptor.forClass(ClientRequestDTO.class);
        verify(clientService).save(captor.capture());

        assertThat(captor.getValue().getName()).isEqualTo(client.getName());
        assertThat(captor.getValue().getPhone_number()).isEqualTo(client.getPhone_number());
        assertThat(captor.getValue().getAddress()).isEqualTo(client.getAddress());
    }



    // Comprueba que @Valid está activo en este endpoint: un body inválido recibe 400 y el servicio no se llama
    @Test
    @WithMockUser(roles = "ADMIN")
    void save_invalidBodyReturns400() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("name", "", "phone_number", "123", "address", "Calle 1"));

        mockMvc.perform(post("/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clientService);
    }




    //Crea  un json para simular el cuerpo requerido para una petición
    private String requestBodyOf(ClientResponseDTO client) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "name", client.getName(),
                "phone_number", client.getPhone_number(),
                "address", client.getAddress()));
    }



}
