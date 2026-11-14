package com.johan.ferreteria.services.impl;

import com.johan.ferreteria.dto.PurchaseDetailRequestDTO;
import com.johan.ferreteria.dto.PurchaseDetailResponseDTO;
import com.johan.ferreteria.entities.Product;
import com.johan.ferreteria.entities.Purchase;
import com.johan.ferreteria.entities.PurchaseDetail;
import com.johan.ferreteria.problem.ResourceNotFoundException;
import com.johan.ferreteria.repositories.ProductRepo;
import com.johan.ferreteria.repositories.PurchaseDetailRepo;
import com.johan.ferreteria.repositories.PurchaseRepo;
import com.johan.ferreteria.services.PurchaseDetailService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@Service
@Transactional
public class PurchaseDetailServiceImpl implements PurchaseDetailService {

    private final PurchaseDetailRepo purchaseDetailRepo;
    private final PurchaseRepo purchaseRepo;
    private final MessageSource messageSource;
    private final ProductRepo productRepo;

    public PurchaseDetailServiceImpl(PurchaseDetailRepo purchaseDetailRepo, MessageSource messageSource,PurchaseRepo purchaseRepo,ProductRepo productRepo) {
        this.purchaseDetailRepo = purchaseDetailRepo;
        this.messageSource = messageSource;
        this.purchaseRepo= purchaseRepo;
        this.productRepo = productRepo;
    }

    @Transactional(readOnly = true)
    @Override
    public List<PurchaseDetailResponseDTO> findAll() {
        return purchaseDetailRepo.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public Page<PurchaseDetailResponseDTO> findAllByPage(Pageable pageable) {
        return purchaseDetailRepo
                .findAll(pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    @Override
    public List<PurchaseDetailResponseDTO> findAllByPurchaseId(Long purchaseId) {

        /**
         * lanzo excepción si la compra no existe
         */
        if(!purchaseRepo.existsById(purchaseId)){
            throw new ResourceNotFoundException(
                    messageSource.getMessage(
                            "purchaseDetail.purchaseId.notFound", new Object[]{purchaseId}, LocaleContextHolder.getLocale()
                    )
            );
        }


        /**
         * retorno la lista de los detalles después de mapearla a la clase DTO
         */
        return StreamSupport.stream(
                purchaseDetailRepo.findByPurchase_Id(purchaseId).spliterator(),
                false
        )
                .map(this::mapToDto)
                .toList();
    }


    @Transactional(readOnly = true)
    @Override
    public PurchaseDetailResponseDTO findById(Long id) {
        /**
         * obtengo la compra o lanzo excepción si no existe
         */
        PurchaseDetail purchase = purchaseDetailRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage(
                                "resource.notfound", new Object[]{id}, LocaleContextHolder.getLocale()
                        )
                ));

        // mapeo el objeto
        return this.mapToDto(purchase);
    }

    /**
     * guardar un detalle de compra (PurchaseDetail) por parte de la ferreteria
     * @param request Detalle que se quiere guardar
     * @return objeto de tipo PurchaseDetailResponseDTO  que representa el detalle guardado
     */
    @Override
    public PurchaseDetailResponseDTO save(PurchaseDetailRequestDTO request) {


        //Obtengo la compra que se le quiere asignar si existe
        Purchase purchase = purchaseRepo.findById(request.getPurchaseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage(
                                "purchaseDetail.saveUpdate.purchaseNotFound", null, LocaleContextHolder.getLocale()
                        )
                ));



        //Obtengo el producto que se le quiere asignar si existe
        Product product = productRepo.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage(
                                "purchaseDetail.saveUpdate.productNotFound", null, LocaleContextHolder.getLocale()
                        )
                ));


        //Creo el objeto para guardar en la base de datos
        PurchaseDetail newDetail = new PurchaseDetail();
        newDetail.setQuantity(request.getQuantity());
        newDetail.setPurchase(purchase);
        newDetail.setProduct(product);
        newDetail.setUnitCost(product.getPrice()); // el costo unitario es el precio actual del producto asignado

        //guardo el detalle
        PurchaseDetail savedDetail = purchaseDetailRepo.save(newDetail);

        //mapeo el detallle a uno de tipo PurchaseDetailResponseDTO
        return this.mapToDto(savedDetail);
    }


    @Override
    public void deleteById(Long id) {

        //si el detalle no existe lanzo excepción
        if(!purchaseDetailRepo.existsById(id)){
            throw new ResourceNotFoundException(
                    messageSource.getMessage(
                            "resource.notfound", new Object[]{id}, LocaleContextHolder.getLocale()
                    )
            );
        }

        // elimino detalle
        purchaseDetailRepo.deleteById(id);

    }


    /**
     * Método para mepear la entidad proveniente de la base de datos a una clase DTO con los campos
     * que quiero exponer
     *
     * @param purchaseDetail objeto proveniente de la base de datos
     * @return objeto de tipo PurchaseDetailResponseDTO con solo los campo que quiero exponer de la entidad
     */
    private PurchaseDetailResponseDTO mapToDto(PurchaseDetail purchaseDetail) {
        return new PurchaseDetailResponseDTO(
                purchaseDetail.getId(),
                purchaseDetail.getPurchase().getId(),
                purchaseDetail.getProduct().getId(),
                purchaseDetail.getQuantity(),
                purchaseDetail.getUnitCost()
        );
    }
}
