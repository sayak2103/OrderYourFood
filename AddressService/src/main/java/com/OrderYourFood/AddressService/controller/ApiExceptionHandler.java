package com.OrderYourFood.AddressService.controller;

import com.OrderYourFood.AddressService.dto.ApiError;
import com.OrderYourFood.AddressService.exception.InvalidArgumentException;
import com.OrderYourFood.AddressService.exception.InvalidOperationException;
import com.OrderYourFood.AddressService.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiError> resourceNotFound(ResourceNotFoundException exp, HttpServletRequest req){
        return error(HttpStatus.NOT_FOUND,"resource Not found Exception", exp.getMessage(), req);
    }
    @ExceptionHandler(InvalidArgumentException.class)
    ResponseEntity<ApiError> invalidArgument(InvalidArgumentException exp, HttpServletRequest req){
        return error(HttpStatus.BAD_REQUEST, "Invalid parameters in request", exp.getMessage(), req);
    }
    @ExceptionHandler(InvalidOperationException.class)
    ResponseEntity<ApiError> invalidOperation(InvalidOperationException exp, HttpServletRequest req){
        return error(HttpStatus.BAD_REQUEST, "Cannot perform the operation", exp.getMessage(), req);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unknownException(Exception e , HttpServletRequest req){
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Unknown Exception , cehck Logs", e.getMessage(), req);
    }

    private ResponseEntity<ApiError> error(HttpStatus httpStatus,String exp,  String msg, HttpServletRequest req){
        return ResponseEntity.status(httpStatus)
                .body(
                        new ApiError(
                                Instant.now(),
                                httpStatus.value(),
                                exp,
                                msg,
                                "/"
                        )
                );
    }

}
