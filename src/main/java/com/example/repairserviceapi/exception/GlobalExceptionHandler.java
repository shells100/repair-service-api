package com.example.repairserviceapi.exception;

import com.example.repairserviceapi.model.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(InvalidRequestArgumentsException.class)
    public ResponseEntity<ErrorResponse> invalidRequestArguments(InvalidRequestArgumentsException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(RepairRequestNotFoundException.class)
    public ResponseEntity<ErrorResponse> repairRequestNotFound(RepairRequestNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(InvalidRepairStatusException.class)
    public ResponseEntity<ErrorResponse> invalidRepairStatus(InvalidRepairStatusException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(RepairResultNotFoundException.class)
    public ResponseEntity<ErrorResponse> repairResultNotFound(RepairResultNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(InvalidRepairResultException.class)
    public ResponseEntity<ErrorResponse> repairResultNotFound(InvalidRepairResultException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(e.getMessage()));
    }
}
