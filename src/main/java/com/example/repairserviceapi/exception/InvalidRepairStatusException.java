package com.example.repairserviceapi.exception;

public class InvalidRepairStatusException extends RuntimeException {
    public InvalidRepairStatusException(String message) {
        super(message);
    }
}
