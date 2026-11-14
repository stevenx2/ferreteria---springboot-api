package com.johan.ferreteria.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * clase DTO para las peticiones de la entidad PurchaseDetail
 * @see com.johan.ferreteria.entities.PurchaseDetail
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PurchaseDetailRequestDTO {

    @NotNull(message = "{purchase.detail.purchaseId.notNull}")
    private Long purchaseId;

    @NotNull(message = "{purchase.detail.productId.notNull}")
    private Long productId;

    @Min(value = 1, message = "{purchase.detail.quantity.min}")
    private int quantity;
}
