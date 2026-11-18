package com.johan.ferreteria.services;


import com.johan.ferreteria.dto.PurchaseDetailRequestDTO;
import com.johan.ferreteria.dto.PurchaseDetailResponseDTO;
import com.johan.ferreteria.dto.PurchaseRequestDTO;
import com.johan.ferreteria.problem.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.context.annotation.Import;
import com.johan.ferreteria.TestcontainersConfiguration;

import java.util.List;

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
public class PurchaseDetailServiceImplTest {

    @Autowired
    private PurchaseDetailService purchaseDetailService;



    @Test
    void testFindAll(){
        List<PurchaseDetailResponseDTO> details = purchaseDetailService.findAll();

        assertNotNull(details);
        assertEquals(6,details.size());
        details.forEach(System.out::println);

    }


    @Test
    void tesFindAllByPage(){
        PageRequest pageRequest = PageRequest.of(0, 3);

        Page<PurchaseDetailResponseDTO> response = purchaseDetailService.findAllByPage(pageRequest);
        assertTrue(response.isFirst()); // es la primera pagina
        assertTrue(response.hasNext()); // existe otra después de esta


        List<PurchaseDetailResponseDTO> details = response.getContent();
        assertEquals(3,details.size());

    }


    @Test
    void testFindAllByPurchaseId(){
        //busco los detalles de la compra con id 1
        List<PurchaseDetailResponseDTO> details = purchaseDetailService.findAllByPurchaseId(1L);

        assertNotNull(details);
        assertEquals(1,details.size()); // la compra solo tiene  un detalle

        //valido los campos del unico detalle de la compra
        PurchaseDetailResponseDTO first = details.getFirst();
        assertEquals(5,first.getProductId());
        assertEquals(50,first.getQuantity());
        assertEquals(20000,first.getUnitCost());
    }


    @Test
    void testFindById(){
        PurchaseDetailResponseDTO details = purchaseDetailService.findById(1L);

        //valido campos
        assertEquals(5,details.getProductId());
        assertEquals(50,details.getQuantity());
        assertEquals(20000,details.getUnitCost());

        //lanza excepción cuando el detalle no existe
        assertThrows(ResourceNotFoundException.class,()-> purchaseDetailService.findById(9999L));
    }


    @Test
    void testSave(){
        PurchaseDetailRequestDTO request = new PurchaseDetailRequestDTO();
        request.setPurchaseId(1L);
        request.setProductId(2L);
        request.setQuantity(140);

        PurchaseDetailResponseDTO saved = purchaseDetailService.save(request);
        assertEquals(2L,saved.getProductId());
        assertEquals(1L,saved.getPurchaseId());
        //el precio unitario debe pertenecer al precio actual del producto 2. En este caso 25.000
        assertEquals(25000,saved.getUnitCost());

        assertEquals(7,purchaseDetailService.findAll().size()); // debe haber un detalle mas. 7 en este caso


    }


    /**
     * test de las excepciones que puede lanzar el método save()
     */
    @Test
    void testSaveThrowsExceptions(){
        //lanza excepción cuando la compra que se quiere asignar no existe. Uso deliberadamente un id de compra inexistente
        assertThrows(ResourceNotFoundException.class,()-> purchaseDetailService.save(new PurchaseDetailRequestDTO(9999L,1L,10)));

        //lanza excepción cuando el producto que se quiere asignar no existe. Uso deliberadamente un id de producto inexistente
        assertThrows(ResourceNotFoundException.class,()-> purchaseDetailService.save(new PurchaseDetailRequestDTO(1L,99999L,10)));
    }


    @Test
    void testDeleteById(){
        purchaseDetailService.deleteById(1L); // elimino el detalle de compra 1
        assertEquals(5,purchaseDetailService.findAll().size()); // debe existir un registro menos

        //Lanza excepción si quiere eliminar un detalle que no existe
        assertThrows(ResourceNotFoundException.class,()-> purchaseDetailService.deleteById(9999L));

    }


    
}
