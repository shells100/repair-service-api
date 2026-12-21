package com.example.repairserviceapi.model;

import org.springframework.data.annotation.Id;

public class RepairRequest {
    @Id
    private final Long id;

    private final String customerName;
    private final String email;
    private final String device;
    private final String description;
    private final RepairStatus status;

    public RepairRequest(Long id, String customerName, String email, String device, String description, RepairStatus status) {
        this.id = id;
        this.customerName = customerName;
        this.email = email;
        this.device = device;
        this.description = description;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public String getDevice() {
        return device;
    }

    public String getDescription() {
        return description;
    }

    public RepairStatus getStatus() {
        return status;
    }
}
