package com.johan.ferreteria.services;

import com.johan.ferreteria.dto.PurchaseDetailRequestDTO;
import com.johan.ferreteria.dto.PurchaseDetailResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * reglas del servicio de las compras de la ferreteria
 */
public interface PurchaseDetailService {


    List<PurchaseDetailResponseDTO> findAll();
    Page<PurchaseDetailResponseDTO> findAllByPage(Pageable pageable);
    // obtener lista de todos los detalles de una compra mediante el id de esta
    List<PurchaseDetailResponseDTO> findAllByPurchaseId(Long purchaseId);

    PurchaseDetailResponseDTO findById(Long id);

    PurchaseDetailResponseDTO save(PurchaseDetailRequestDTO request);


    void deleteById(Long id);


}
