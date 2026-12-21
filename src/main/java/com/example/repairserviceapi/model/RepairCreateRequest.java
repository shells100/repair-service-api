package com.example.repairserviceapi.model;

public record RepairCreateRequest(String customerName, String email, String device, String description) {
}
