package com.johan.ferreteria.problem;

import jakarta.validation.ConstraintViolationException;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Controlador de error de la Api.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;


    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    // 404 - Recurso no encontrado
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleResourceNotFound(
            ResourceNotFoundException ex) {

        ErrorDetails error = new ErrorDetails(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }


    // 404 - No se encontraron los detalles de una venta
    @ExceptionHandler(SaleNoDetailsRegisteredException.class)
    public ResponseEntity<ErrorDetails> handleSaleNoDetailsRegistered(SaleNoDetailsRegisteredException ex) {


        ErrorDetails error = new ErrorDetails(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

    }


    // 404 - No se encontraron ventas por parte de un proveedor a la ferreteria (Purchase)
    @ExceptionHandler(SupplierNoSalesRegisteredException.class)
    public ResponseEntity<ErrorDetails> handleSupplierNoSalesRegistered(SupplierNoSalesRegisteredException ex) {
        ErrorDetails error = new ErrorDetails(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }


    // 400 - Datos enviados incorrectamente en el cuerpo de la petición
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> handleValidation(
            MethodArgumentNotValidException ex) {

        /**
         * creo un mensaje con los campos que se mandaron mal en el cuerpo de la petición y su mensaje de error por defecto.
         */
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; ")); // separo cada campo que generó el error con ";"

        ErrorDetails error = new ErrorDetails(
                message,
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity.badRequest().body(error);
    }


    // 400 - Parámetros de ruta o consulta que no cumplen las validaciones
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDetails> handleConstraintViolation(
            ConstraintViolationException ex) {

        ErrorDetails error = new ErrorDetails(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity.badRequest().body(error);
    }


    // 400 - Tipo de dato incorrecto en un parámetro
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDetails> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            Locale locale) {

        String message = messageSource.getMessage(
                "request.parameterTypeMismatch.error",
                new Object[]{ex.getName()},
                locale
        );

        ErrorDetails error = new ErrorDetails(
                message,
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity.badRequest().body(error);
    }


    // 400 - JSON mal formado o incompatible con el DTO
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDetails> handleInvalidJson(
            HttpMessageNotReadableException ex,
            Locale locale) {

        String message = messageSource.getMessage(
                "request.invalidJson.error",
                null,
                locale
        );

        ErrorDetails error = new ErrorDetails(
                message,
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity.badRequest().body(error);
    }


    // 409 - Conflicto con la integridad de la base de datos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDetails> handleDataIntegrity(
            DataIntegrityViolationException ex,
            Locale locale) {

        String message = messageSource.getMessage(
                "request.dataIntegrityViolation.error",
                null,
                locale
        );

        ErrorDetails error = new ErrorDetails(
                message,
                HttpStatus.CONFLICT.value()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }


    //Cuando no tienes los roles necesarios para acceder a un recurso
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<?> handleAuthorizationDeniedException(AuthorizationDeniedException ex, Locale locale) {


        String message = messageSource.getMessage(
                "request.authorizationDenied.error",
                null,
                locale
        );

        ErrorDetails error = new ErrorDetails(
                message,
                HttpStatus.FORBIDDEN.value()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }


    // Errores HTTP controlados
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorDetails> handleResponseStatusException(ResponseStatusException ex) {
        int status = ex.getStatusCode().value();
        ErrorDetails error = new ErrorDetails(ex.getReason(), status);
        return ResponseEntity.status(ex.getStatusCode()).body(error);
    }


    // 500 - Cualquier error inesperado que no tenga un manejador específico
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> handleGlobalException(
            Exception ex,
            Locale locale) {

        String message = messageSource.getMessage(
                "request.internalServerError.error",
                null,
                locale
        );

        ErrorDetails error = new ErrorDetails(
                message,
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }


    // 400 - se realizó una petición de manera incorrecta, por ahora solo contempla errores de creación de un usuario.
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorDetails> handleBadRequestException(BadRequestException ex) {

        ErrorDetails error = new ErrorDetails(ex.getMessage()
                , HttpStatus.BAD_REQUEST.value());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }


}
