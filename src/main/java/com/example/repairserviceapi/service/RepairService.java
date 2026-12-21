package com.example.repairserviceapi.service;

import com.example.repairserviceapi.exception.*;
import com.example.repairserviceapi.model.*;
import com.example.repairserviceapi.repository.RepairRequestRepository;
import com.example.repairserviceapi.repository.RepairResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RepairService {
    private final RepairRequestRepository repository;
    private final RepairResultRepository resultRepository;

    public RepairService(RepairRequestRepository repository,
                         RepairResultRepository resultRepository) {
        this.repository = repository;
        this.resultRepository = resultRepository;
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

    @Transactional
    public RepairResult moveRequestToCompleted(long id, RepairResultRequest req) {
        RepairRequest request = getRequestById(id);

        if (request.getStatus() == RepairStatus.NEW) {
            throw new InvalidRepairStatusException("Ремонт еще не начат");
        } else if (request.getStatus() == RepairStatus.COMPLETED) {
            throw new InvalidRepairStatusException("Ремонт уже завершён");
        } else if (req.workDescription() == null || req.workDescription().isBlank()) {
            throw new InvalidRepairResultException("Некорректное описание работ");
        } else if (req.price() == null) {
            throw new InvalidRepairResultException("Стоимость отсутствует");
        } else if (req.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidRepairResultException("Отрицательная или нулевая стоимость");
        }

        repository.moveRequestToCompleted(id);
//        simulateError();

        RepairResult repairResult = new RepairResult(
                null,
                id,
                req.workDescription(),
                req.price()
        );
        return resultRepository.save(repairResult);
    }

    public RepairResult getRepairResultById(long id) {
        return resultRepository.getRepairResultById(id).orElseThrow(
                () -> new RepairResultNotFoundException("Результат ремонта отсутствует")
        );
    }

    private void simulateError() {
        throw new RuntimeException();
    }

    private void fieldValidation(String... fields) {
        for (String f : fields) {
            if (f == null || f.isBlank()) {
                throw new InvalidRequestArgumentsException("Некорректные данные заявки");
            }
        }
    }
}
