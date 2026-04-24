package com.djaka.sporteventtracker.configuration;

import com.djaka.sporteventtracker.common.DomainException;
import com.djaka.sporteventtracker.common.RestApiErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class RestApiExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<RestApiErrorResponse> handleException(DomainException exception) {
        log.debug("Domain exception handled: {}", exception.getMessage());
        var errorResponse = RestApiErrorResponse.fromDomainException(exception);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RestApiErrorResponse> handleException(Exception exception) {
        log.error(exception.getMessage(), exception);
        var errorResponse = RestApiErrorResponse.unknownException();
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
