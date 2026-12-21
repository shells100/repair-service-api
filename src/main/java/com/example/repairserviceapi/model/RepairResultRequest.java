package com.example.repairserviceapi.model;

import java.math.BigDecimal;

public record RepairResultRequest(String workDescription, BigDecimal price) {
}
