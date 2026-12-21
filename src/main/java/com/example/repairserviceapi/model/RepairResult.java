package com.example.repairserviceapi.model;

import java.math.BigDecimal;

public class RepairResult {
    private final long id;
    private final long requestId;
    private final String workDescription;
    private final BigDecimal price;

    public RepairResult(long id, long requestId, String workDescription, BigDecimal price) {
        this.id = id;
        this.requestId = requestId;
        this.workDescription = workDescription;
        this.price = price;
    }

    public long getId() {
        return id;
    }

    public long getRequestId() {
        return requestId;
    }

    public String getWorkDescription() {
        return workDescription;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
