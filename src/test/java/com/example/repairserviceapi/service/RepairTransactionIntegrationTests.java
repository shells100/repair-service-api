package com.example.repairserviceapi.service;

import com.example.repairserviceapi.model.RepairCreateRequest;
import com.example.repairserviceapi.model.RepairResultRequest;
import com.example.repairserviceapi.model.RepairStatus;
import com.example.repairserviceapi.repository.RepairRequestRepository;
import com.example.repairserviceapi.repository.RepairResultRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@SpringBootTest
@ActiveProfiles("test")
public class RepairTransactionIntegrationTests {
    private RepairService service;
    private RepairRequestRepository requestRepository;
    private RepairResultRepository resultRepository;

    @Autowired
    public RepairTransactionIntegrationTests(RepairService service, RepairRequestRepository requestRepository,
                                             @MockitoBean RepairResultRepository resultRepository) {
        this.service = service;
        this.requestRepository = requestRepository;
        this.resultRepository = resultRepository;
    }

    @Test
    @DisplayName("Проверка транзакционности сервиса")
    public void successfulTestTransactionalityService() {
        RepairCreateRequest req = new RepairCreateRequest(
                "Алексей Смирнов",
                "alex@example.com",
                "iPhone 15 Pro",
                "Не работает камера"
        );
        long id = service.createRequest(req).getId();

        service.moveRequestToProgress(id);
        assertEquals(RepairStatus.IN_PROGRESS, requestRepository.findById(id).orElseThrow().getStatus());

        given(resultRepository.save(any())).willThrow(new IllegalStateException("Ошибка сохранения"));
        RepairResultRequest resultReq = new RepairResultRequest(
                "fdsfds",
                new BigDecimal("1000.00")
        );

        var exception = assertThrows(IllegalStateException.class, () -> service.moveRequestToCompleted(id, resultReq));
        verify(resultRepository).save(any());
        assertAll(
                () -> assertEquals("Ошибка сохранения", exception.getMessage()),
                () -> assertEquals(RepairStatus.IN_PROGRESS, requestRepository.findById(id).orElseThrow().getStatus())
        );

        requestRepository.deleteById(id);
    }
}
