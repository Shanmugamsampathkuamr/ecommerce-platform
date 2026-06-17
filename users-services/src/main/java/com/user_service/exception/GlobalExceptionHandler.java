package com.user_service.exception;


import com.user_service.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {



   @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String , String>> handleValidationException(MethodArgumentNotValidException ex){
       Map<String , String> errors = new HashMap<>();
       ex.getBindingResult()
               .getAllErrors()
               .forEach(error->{
                   String field = ((FieldError) error).getField();
                   String message = error.getDefaultMessage();
                   errors.put(field , message);
               });
       log.warn("Validation failed: {}",errors);

       return ResponseEntity
               .badRequest()
               .body(errors);
   }


   @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex , HttpServletRequest request){
       log.warn("Bad request: {}",ex.getMessage());

       ErrorResponse error = ErrorResponse.builder()
               .status(400)
               .error("Bad Request")
               .message(ex.getMessage())
               .path(request.getRequestURI())
               .timestamp(LocalDateTime.now())
               .build();

       return ResponseEntity.badRequest().body(error);


   }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse>
    handleGenericError(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unexpected error: {}",
                ex.getMessage(), ex);


        ErrorResponse error = ErrorResponse.builder()
                .status(500)
                .error("Internal Server Error")
                .message("Something went wrong!")

                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity
                .internalServerError()
                .body(error);
    }



}
