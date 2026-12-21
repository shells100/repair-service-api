package com.example.repairserviceapi.service;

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
        if (req.customerName().isBlank()
                || req.email().isBlank()
                || req.device().isBlank()
                || req.description().isBlank()) {
            throw new InvalidRequestArgumentsException("Некорректные данные заявки");
        }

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
}
