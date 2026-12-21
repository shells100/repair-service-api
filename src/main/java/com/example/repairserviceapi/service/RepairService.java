package com.example.repairserviceapi.service;

import com.example.repairserviceapi.exception.InvalidRepairStatusException;
import com.example.repairserviceapi.exception.InvalidRequestArgumentsException;
import com.example.repairserviceapi.exception.RepairRequestNotFoundException;
import com.example.repairserviceapi.model.RepairCreateRequest;
import com.example.repairserviceapi.model.RepairRequest;
import com.example.repairserviceapi.model.RepairStatus;
import com.example.repairserviceapi.repository.RepairRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RepairService {
    private final RepairRequestRepository repository;

    public RepairService(RepairRequestRepository repository) {
        this.repository = repository;
    }

    public RepairRequest createRequest(RepairCreateRequest req) {
        fieldValidation(req.customerName(), req.email(), req.device(), req.description());

        RepairRequest request = new RepairRequest(
                null,
                req.customerName(),
                req.email(),
                req.device(),
                req.description(),
                RepairStatus.NEW
        );

        return repository.save(request);
    }

    public Iterable<RepairRequest> getAllRequests() {
        return repository.findAll();
    }

    public RepairRequest getRequestById(long id) {
        return repository.findById(id).orElseThrow(
                () -> new RepairRequestNotFoundException("Заявка отсутствует")
        );
    }

    public List<RepairRequest> getRequestsByEmail(String email) {
        return repository.getRepairRequestByEmail(email);
    }

    public List<RepairRequest> getActiveRequests() {
        return repository.getActiveRequests();
    }

    public void moveRequestToProgress(long id) {
        RepairRequest request = getRequestById(id);

        if (request.getStatus() == RepairStatus.IN_PROGRESS) {
            throw new InvalidRepairStatusException("Ремонт уже начат");
        } else if (request.getStatus() == RepairStatus.COMPLETED) {
            throw new InvalidRepairStatusException("Ремонт уже завершён");
        }

        repository.moveRequestToProgress(id);
    }

    private void fieldValidation(String field1, String field2, String field3, String field4) {
        if (field1 == null || field1.isBlank() ||
                field2 == null || field2.isBlank() ||
                field3 == null || field3.isBlank() ||
                field4 == null || field4.isBlank()) {
            throw new InvalidRequestArgumentsException("Некорректные данные заявки");
        }
    }
}
