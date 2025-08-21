package com.example.Exchange.exception;


import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ExceptionTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    public void testHandleBookNotFoundException() {
        BookNotFoundException ex = new BookNotFoundException("Book not found");
        ResponseEntity<Map<String, String>> response = handler.handleBookNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Book not found", response.getBody().get("error"));
    }

    @Test
    public void testHandleFileEmptyException() {
        FileEmptyException ex = new FileEmptyException("File is empty");
        ResponseEntity<Map<String, String>> response = handler.handleFileEmpty(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("File is empty", response.getBody().get("error"));
    }
}
