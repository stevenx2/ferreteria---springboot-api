package com.johan.ferreteria.problem;

/**
 * Esta excepción es usada cuando, por ejemplo, se quiere buscar todos los detalles de
 * una venta pera esta no tiene ninguno. Esta excepción la lanzo en la implementación del servicio SaleDetailService, en el método findBySaleId(Long id);.
 * Esta excepción raramente se lanzaria en un entorno donde se obliga a una venta a tener mínimo un detalle de venta, pero aún
 * así puede ser útil para ver que ventas no tiene detalles y eliminarlas si se quiere
 * @see com.johan.ferreteria.entities.Sale
 * @see com.johan.ferreteria.entities.SaleDetail
 * @see com.johan.ferreteria.services.SaleDetailService
 */
public class SaleNoDetailsRegisteredException extends RuntimeException {
    public SaleNoDetailsRegisteredException(String message) {
        super(message);
    }
}
