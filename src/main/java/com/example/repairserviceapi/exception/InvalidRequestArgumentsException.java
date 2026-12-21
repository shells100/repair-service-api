package com.example.repairserviceapi.exception;

public class InvalidRequestArgumentsException extends RuntimeException {
    public InvalidRequestArgumentsException(String message) {
        super(message);
    }
}
