package com.example.Exchange.exception;

public class FileEmptyException extends RuntimeException {

    public FileEmptyException(String message) {
        super(message);
    }
}
