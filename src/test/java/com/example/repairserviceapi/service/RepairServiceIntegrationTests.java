package com.example.repairserviceapi.service;

import com.example.repairserviceapi.model.*;
import com.example.repairserviceapi.repository.RepairRequestRepository;
import com.example.repairserviceapi.repository.RepairResultRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class RepairServiceIntegrationTests {
    private RepairService service;
    private RepairRequestRepository requestRepository;
    private RepairResultRepository resultRepository;

    @Autowired
    public RepairServiceIntegrationTests(RepairService service, RepairRequestRepository requestRepository, RepairResultRepository resultRepository) {
        this.service = service;
        this.requestRepository = requestRepository;
        this.resultRepository = resultRepository;
    }

    @Test
    @Transactional
    @DisplayName("Успешное создание заявки")
    public void successfulCreateRequest() {
        RepairCreateRequest req = new RepairCreateRequest(
              "Алексей Смирнов",
              "alex@example.com",
              "iPhone 15 Pro",
              "Не работает камера"
        );

        long id = service.createRequest(req).getId();
        RepairRequest readyReq = requestRepository.findById(id).orElseThrow();

        assertAll(
                () -> assertTrue(id > 0),
                () -> assertEquals(req.customerName(), readyReq.getCustomerName()),
                () -> assertEquals(req.email(), readyReq.getEmail()),
                () -> assertEquals(req.device(), readyReq.getDevice()),
                () -> assertEquals(req.description(), readyReq.getDescription()),
                () -> assertEquals(RepairStatus.NEW, readyReq.getStatus())
        );
    }

    @Test
    @Transactional
    @DisplayName("Полный жизненный цикл заявки")
    public void successfulRequestCycle() {
        RepairCreateRequest req = new RepairCreateRequest(
                "Артём Парахин",
                "artem@example.com",
                "MacBook Air",
                "Не работает клавиатура"
        );

        long requestId = service.createRequest(req).getId();
        service.moveRequestToProgress(requestId);

        RepairRequest readyReq = requestRepository.findById(requestId).orElseThrow();
        assertEquals(RepairStatus.IN_PROGRESS, readyReq.getStatus());

        RepairResultRequest resultReq = new RepairResultRequest(
                "Замена клавиатуры",
                new BigDecimal("8500.00")
        );
        long resultId = service.moveRequestToCompleted(requestId, resultReq).getId();

        RepairRequest repairRequest = requestRepository.findById(requestId).orElseThrow();
        RepairResult repairResult = resultRepository.findById(resultId).orElseThrow();

        assertAll(
                () -> assertNotNull(repairRequest),
                () -> assertEquals(RepairStatus.COMPLETED, repairRequest.getStatus()),
                () -> assertNotNull(repairResult),
                () -> assertEquals(requestId, repairResult.getRequestId()),
                () -> assertEquals(resultReq.workDescription(), repairResult.getWorkDescription()),
                () -> assertEquals(resultReq.price(), repairResult.getPrice())
        );
    }
}
