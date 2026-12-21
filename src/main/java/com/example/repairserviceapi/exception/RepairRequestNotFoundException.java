package com.example.repairserviceapi.exception;

public class RepairRequestNotFoundException extends RuntimeException {
    public RepairRequestNotFoundException(String message) {
        super(message);
    }
}
