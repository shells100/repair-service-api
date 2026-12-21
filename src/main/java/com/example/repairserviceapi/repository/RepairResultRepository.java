package com.example.repairserviceapi.repository;

import com.example.repairserviceapi.model.RepairResult;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface RepairResultRepository extends CrudRepository<RepairResult, Long> {
    Optional<RepairResult> getRepairResultByRequestId(long requestId);
}
