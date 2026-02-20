package com.featureflag.feature_flag_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateFeatureException.class)
    public ResponseEntity<String> handleDuplicateException(DuplicateFeatureException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(FeatureNotFoundException.class)
    public ResponseEntity<String> handleFeatureNotFound(FeatureNotFoundException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleException(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request");
    }
}
