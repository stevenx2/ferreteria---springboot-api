package com.johan.ferreteria.dto;


import lombok.*;

/**
 * Clase DTO para las respuestas de la entidad PurchaseDetail
 * @see com.johan.ferreteria.entities.PurchaseDetail
 */
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseDetailResponseDTO {

    private Long id;

    private Long purchaseId;

    private Long productId;

    private int quantity;

    private double unitCost;
}
