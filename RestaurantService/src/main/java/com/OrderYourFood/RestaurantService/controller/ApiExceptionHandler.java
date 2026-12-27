package com.OrderYourFood.RestaurantService.controller;

import com.OrderYourFood.RestaurantService.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {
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
