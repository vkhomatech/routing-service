package com.vkhoma.routingservice.route.controller.advice;

import com.vkhoma.routingservice.exception.CountryNotFoundException;
import com.vkhoma.routingservice.exception.RouteNotFoundException;
import com.vkhoma.routingservice.route.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CountryNotFoundException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleCountryNotFound(CountryNotFoundException ex) {
        return Mono.just(ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(ex.getMessage())));
    }

    @ExceptionHandler(RouteNotFoundException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleRouteNotFound(RouteNotFoundException ex) {
        return Mono.just(ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(ex.getMessage())));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleGenericException(Exception ex) {
        return Mono.just(ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(ex.getMessage())));
    }

}
