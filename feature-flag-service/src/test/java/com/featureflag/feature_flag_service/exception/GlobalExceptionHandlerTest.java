package com.featureflag.feature_flag_service.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleDuplicateException_returnsConflictStatusAndMessage() {
        DuplicateFeatureException ex = new DuplicateFeatureException("duplicate");

        ResponseEntity<String> response = handler.handleDuplicateException(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("duplicate", response.getBody());
    }

    @Test
    void handleFeatureNotFound_returnsConflictStatusAndMessage() {
        FeatureNotFoundException ex = new FeatureNotFoundException("not found");

        ResponseEntity<String> response = handler.handleFeatureNotFound(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("not found", response.getBody());
    }

    @Test
    void handleException_returnsBadRequestWithGenericMessage() {
        ResponseEntity<String> response = handler.handleException();

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid request", response.getBody());
    }
}

