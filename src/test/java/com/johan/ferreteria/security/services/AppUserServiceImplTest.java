package com.johan.ferreteria.security.services;


import com.johan.ferreteria.TestcontainersConfiguration;
import com.johan.ferreteria.problem.ResourceNotFoundException;
import com.johan.ferreteria.security.dto.AppUserResponseDTO;
import com.johan.ferreteria.security.repositories.AppUserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;

import static org.junit.jupiter.api.Assertions.*;

/**
 * tests para el servicio de usuarios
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
@Import(TestcontainersConfiguration.class)
@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
public class AppUserServiceImplTest {

    @Autowired
    private AppUserService appUserService;

    @Autowired
    private AppUserRepository appUserRepository;


    @Sql(value = "classpath:testcontainers/insert-inactive-user.sql")
    @Test
    void testFindById() {
            AppUserResponseDTO user = appUserService.findById(1);

            assertNotNull(user);
            assertEquals("carlos_cliente",user.username());
            assertTrue(user.enabled());
            // en caso de que el usuario no exista
            assertThrows(ResourceNotFoundException.class,()-> appUserService.findById(999));

            //en caso de que el usuario exista pero esté inactivo
            assertTrue(appUserRepository.existsById(5)); // el registro existe en la base de datos
            assertThrows(ResourceNotFoundException.class,()-> appUserService.findById(5)); // pero al estar inactivo, se toma como que no existe
    }
}
