package com.example.repairserviceapi.repository;

import com.example.repairserviceapi.model.RepairRequest;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface RepairRequestRepository extends CrudRepository<RepairRequest, Long> {
    List<RepairRequest> getRepairRequestByEmail(String email);

    @Query("SELECT * FROM repair_request WHERE status IN ('NEW', 'IN_PROGRESS') ORDER BY id")
    List<RepairRequest> getActiveRequests();

    @Query("UPDATE repair_request SET status = 'IN_PROGRESS' WHERE id = :id")
    @Modifying
    void moveRequestToProgress(long id);

    @Query("UPDATE repair_request SET status = 'COMPLETED' WHERE id = :id")
    @Modifying
    void moveRequestToCompleted(long id);
}