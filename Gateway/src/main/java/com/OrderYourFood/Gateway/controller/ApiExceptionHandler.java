package com.OrderYourFood.Gateway.controller;

import com.OrderYourFood.Gateway.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", " Invalid login credentials"));
    }


    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unknownException(Exception e , HttpServletRequest req){
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Exception Occurred , cehck Logs", e.getMessage(), req);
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
