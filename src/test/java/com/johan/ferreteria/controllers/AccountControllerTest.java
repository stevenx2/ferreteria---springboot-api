package com.johan.ferreteria.controllers;


import com.johan.ferreteria.dto.ClientResponseDTO;
import com.johan.ferreteria.security.SecurityConfig;
import com.johan.ferreteria.security.dto.AppUserResponseDTO;
import com.johan.ferreteria.services.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import com.johan.ferreteria.dto.CreateAccountRequest;
import com.johan.ferreteria.dto.CreateStaffRequest;
import com.johan.ferreteria.problem.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import(SecurityConfig.class)
public class AccountControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String ACCOUNT_URL = "/v1/clients/1/account";
    private static final String STAFF_URL = "/v1/users";

    private ClientResponseDTO clientWithAccount;
    private AppUserResponseDTO staffUser;

    @BeforeEach
    void setUp() {
        // el cliente 1 acaba de recibir su usuario (id 9); y el usuario de staff creado tiene id 5
        clientWithAccount = new ClientResponseDTO(1L, "client1", "1111111111", "address1", 9);
        staffUser = new AppUserResponseDTO(5, "maria_web", true);

        given(accountService.createAccountForClient(eq(1L), any(CreateAccountRequest.class))).willReturn(clientWithAccount);
        given(accountService.createStaff(any(CreateStaffRequest.class))).willReturn(staffUser);
    }

    // Cuerpo válido de cada endpoint; los tests cambian solo lo que necesitan
    private Map<String, Object> validBodyFor(String url) {
        Map<String, Object> body = new HashMap<>();
        body.put("username", "maria_web");
        body.put("password", "SecurePassword123!");
        if (url.equals(STAFF_URL)) {
            body.put("roles", List.of("EMPLOYEE"));
        }
        return body;
    }

    // Valores inválidos de username y password, probados en los dos endpoints (url, campo, valor)
    static Stream<Arguments> invalidCredentials() {
        return Stream.of(ACCOUNT_URL, STAFF_URL).flatMap(url -> Stream.of(
                Arguments.of(url, "username", ""),
                Arguments.of(url, "username", "abc"),            // menos de 4
                Arguments.of(url, "username", "x".repeat(61)),   // más de 60
                Arguments.of(url, "password", ""),
                Arguments.of(url, "password", "short"),          // menos de 8
                Arguments.of(url, "password", "x".repeat(73)))); // más de 72
    }

    // Valores inválidos para el campo roles de createStaff
    static Stream<Arguments> invalidRoles() {
        return Stream.of(
                Arguments.of((Object) null),   // sin el campo roles
                Arguments.of(List.of()),       // lista vacía
                Arguments.of(List.of("")),     // rol en blanco
                Arguments.of(List.of("CLIENT")), // CLIENT no se crea desde este endpoint
                Arguments.of(List.of("admin"))); // minúsculas
    }

    // Comprueba qué roles pueden usar cada endpoint:
// crear cuenta de cliente -> ADMIN y EMPLOYEE; crear usuario de staff -> solo ADMIN
    @ParameterizedTest
    @CsvSource({
            ACCOUNT_URL + ",ADMIN,201", ACCOUNT_URL + ",EMPLOYEE,201", ACCOUNT_URL + ",CLIENT,403",
            STAFF_URL + ",ADMIN,201",   STAFF_URL + ",EMPLOYEE,403",   STAFF_URL + ",CLIENT,403"
    })
    void protectedEndpoints_respectRoles(String url, String role, int expectedStatus) throws Exception {
        mockMvc.perform(post(url)
                        .with(user("test").roles(role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validBodyFor(url))))
                .andExpect(status().is(expectedStatus));
    }

    // Comprueba que createAccount devuelve 201 con el cliente, que Location apunta al usuario creado
// y que el id de la URL y los datos del body llegan al servicio
    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createAccount_returnsCreatedWithLocationOfTheNewUser() throws Exception {
        mockMvc.perform(post(ACCOUNT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validBodyFor(ACCOUNT_URL))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/users/9")))
                .andExpect(jsonPath("$.client_id").value(1))
                .andExpect(jsonPath("$.name").value("client1"));

        ArgumentCaptor<CreateAccountRequest> captor = ArgumentCaptor.forClass(CreateAccountRequest.class);
        verify(accountService).createAccountForClient(eq(1L), captor.capture());

        assertThat(captor.getValue().username()).isEqualTo("maria_web");
        assertThat(captor.getValue().password()).isEqualTo("SecurePassword123!");
    }

    // Comprueba que createStaff devuelve 201 con el usuario, que Location apunta a él
// y que username, password y roles llegan al servicio
    @Test
    @WithMockUser(roles = "ADMIN")
    void createStaff_returnsCreatedWithLocationAndPassesTheBody() throws Exception {
        mockMvc.perform(post(STAFF_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validBodyFor(STAFF_URL))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/users/5")))
                .andExpect(jsonPath("$.id").value(5));

        ArgumentCaptor<CreateStaffRequest> captor = ArgumentCaptor.forClass(CreateStaffRequest.class);
        verify(accountService).createStaff(captor.capture());

        assertThat(captor.getValue().username()).isEqualTo("maria_web");
        assertThat(captor.getValue().password()).isEqualTo("SecurePassword123!");
        assertThat(captor.getValue().roles()).containsExactly("EMPLOYEE");
    }

    // Comprueba las reglas de username y password en los dos endpoints: campo inválido -> 400 y el servicio no se llama
    @ParameterizedTest
    @MethodSource("invalidCredentials")
    @WithMockUser(roles = "ADMIN")
    void invalidCredentials_return400(String url, String field, String invalidValue) throws Exception {
        Map<String, Object> body = validBodyFor(url);
        body.put(field, invalidValue);

        mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(accountService);
    }

    // Comprueba que createStaff rechaza roles ausentes, vacíos, en blanco o distintos de ADMIN y EMPLOYEE
    @ParameterizedTest
    @MethodSource("invalidRoles")
    @WithMockUser(roles = "ADMIN")
    void createStaff_invalidRolesReturn400(List<String> roles) throws Exception {
        Map<String, Object> body = validBodyFor(STAFF_URL);
        if (roles == null) {
            body.remove("roles");
        } else {
            body.put("roles", roles);
        }

        mockMvc.perform(post(STAFF_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(accountService);
    }

    // Comprueba que un BadRequestException del servicio (por ejemplo, el cliente ya tiene cuenta) se devuelve como 400 con su mensaje
    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createAccount_clientThatAlreadyHasAccountReturns400() throws Exception {
        given(accountService.createAccountForClient(eq(1L), any(CreateAccountRequest.class)))
                .willThrow(new BadRequestException("The client already has a web account"));

        mockMvc.perform(post(ACCOUNT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validBodyFor(ACCOUNT_URL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The client already has a web account"));
    }
}
