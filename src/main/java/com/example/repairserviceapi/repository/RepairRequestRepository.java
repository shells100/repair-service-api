package com.example.repairserviceapi.repository;

import com.example.repairserviceapi.model.RepairRequest;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface RepairRequestRepository extends CrudRepository<RepairRequest, Long> {
    List<RepairRequest> getRepairRequestByEmail(String email);
}