package com.example.repairserviceapi.service;

import com.example.repairserviceapi.exception.*;
import com.example.repairserviceapi.model.*;
import com.example.repairserviceapi.repository.RepairRequestRepository;
import com.example.repairserviceapi.repository.RepairResultRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RepairServiceTests {
    @Mock
    private RepairRequestRepository requestRepository;

    @Mock
    private RepairResultRepository resultRepository;

    @InjectMocks
    private RepairService service;


    @Test
    @DisplayName("Успешный поиск существующей заявки")
    public void successfulFindRequestById() {
        RepairRequest ticket = new RepairRequest(
                1L,
                "Иван Иванов",
                "ivan@example.com",
                "iPhone 15",
                "Разбит дисплей",
                RepairStatus.NEW
        );

        given(requestRepository.findById(1L)).willReturn(Optional.of(ticket));
        RepairRequest responseTicket = service.getRequestById(1L);

        assertAll(() -> assertEquals(ticket, responseTicket),
                () -> assertEquals(1L, responseTicket.getId()),
                () -> assertEquals(RepairStatus.NEW, responseTicket.getStatus()));
        verify(requestRepository).findById(1L);
    }

    @Test
    @DisplayName("Поиск несуществующей заявки")
    public void failedFindRequestById() {
        given(requestRepository.findById(999L)).willReturn(Optional.empty());

        var exception = assertThrows(RepairRequestNotFoundException.class, () -> service.getRequestById(999L));
        assertEquals("Заявка отсутствует", exception.getMessage());

        verify(requestRepository).findById(999L);
    }

    @Test
    @DisplayName("Успешное начало ремонта")
    public void successfulProcessRepairRequestToInProgress() {
        RepairRequest ticket = new RepairRequest(
                1L,
                "Иван Иванов",
                "ivan@example.com",
                "iPhone 15",
                "Разбит дисплей",
                RepairStatus.NEW
        );
        given(requestRepository.findById(1L)).willReturn(Optional.of(ticket));

        assertDoesNotThrow(() -> service.moveRequestToProgress(1L));
        verify(requestRepository).findById(1L);
        verify(requestRepository).moveRequestToProgress(1L);
    }

    @Test
    @DisplayName("Попытка повторно начать действующий ремонт")
    public void failedTwoTimeProcessRepairRequestToInProgress() {
        RepairRequest ticket = new RepairRequest(
                1L,
                "Иван Иванов",
                "ivan@example.com",
                "iPhone 15",
                "Разбит дисплей",
                RepairStatus.IN_PROGRESS
        );
        given(requestRepository.findById(1L)).willReturn(Optional.of(ticket));

        var exception = assertThrows(InvalidRepairStatusException.class,
                () -> service.moveRequestToProgress(1L));
        assertEquals("Ремонт уже начат", exception.getMessage());
        verify(requestRepository).findById(1L);
        verify(requestRepository, never()).moveRequestToProgress(anyLong());
    }

    @Test
    @DisplayName("Попытка повторно начать завершённый ремонт")
    public void failedCompletedRepairRequestProcessToInProgress() {
        RepairRequest ticket = new RepairRequest(
                1L,
                "Иван Иванов",
                "ivan@example.com",
                "iPhone 15",
                "Разбит дисплей",
                RepairStatus.COMPLETED
        );
        given(requestRepository.findById(1L)).willReturn(Optional.of(ticket));

        var exception = assertThrows(InvalidRepairStatusException.class,
                () -> service.moveRequestToProgress(1L));
        assertEquals("Ремонт уже завершён", exception.getMessage());
        verify(requestRepository).findById(1L);
        verify(requestRepository, never()).moveRequestToProgress(anyLong());
    }

    @Test
    @DisplayName("Попытка начать несуществующий ремонт")
    public void failedProcessNotFoundRepairRequestToInProgress() {
        given(requestRepository.findById(999L)).willReturn(Optional.empty());

        var exception = assertThrows(RepairRequestNotFoundException.class,
                () -> service.moveRequestToProgress(999L));
        assertEquals("Заявка отсутствует", exception.getMessage());

        verify(requestRepository).findById(999L);
        verify(requestRepository, never()).moveRequestToProgress(anyLong());
    }

    @Test
    @DisplayName("Некорректное имя при создании заявки")
    public void failedCreateRepairRequestWithNullName() {
        RepairCreateRequest request = new RepairCreateRequest(
                null,
                "ivan@example.com",
                "Samsung Galaxy S25",
                "Не заряжается"
        );

        var exception = assertThrows(InvalidRequestArgumentsException.class,
                () -> service.createRequest(request));
        assertEquals("Некорректные данные заявки", exception.getMessage());

        verify(requestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Некорректное описание при создании заявки")
    public void failedCreateRepairRequestWithBlankDescription() {
        RepairCreateRequest request = new RepairCreateRequest(
                "Иван Иванов",
                "ivan@example.com",
                "Samsung Galaxy S25",
                "  "
        );

        var exception = assertThrows(InvalidRequestArgumentsException.class,
                () -> service.createRequest(request));
        assertEquals("Некорректные данные заявки", exception.getMessage());

        verify(requestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Успешное создание заявки")
    public void successfulCreateRepairRequest() {
        RepairCreateRequest req = new RepairCreateRequest(
                "Иван Иванов",
                "ivan@example.com",
                "Samsung Galaxy S25",
                "Не реагирует на нажатия"
        );
        given(requestRepository.save(any(RepairRequest.class))).willReturn(
                new RepairRequest(
                        15L,
                        req.customerName(),
                        req.email(),
                        req.device(),
                        req.description(),
                        RepairStatus.NEW
                )
        );

        RepairRequest responseTicket = service.createRequest(req);

        assertAll(
                () -> assertNotNull(responseTicket),
                () -> assertEquals(15L, responseTicket.getId()),
                () -> assertEquals(RepairStatus.NEW, responseTicket.getStatus())
        );

        verify(requestRepository).save(any());
    }

    @Test
    @DisplayName("Успешное получение результатов ремонта")
    public void successfulGetRepairResult() {
        given(resultRepository.getRepairResultByRequestId(10L)).willReturn(Optional.of(new RepairResult(
                1L,
                10L,
                "Замена дисплея",
                new BigDecimal("7500.00")
        )));

        RepairResult repairResult = service.getRepairResultById(10L);

        assertAll(
                () -> assertNotNull(repairResult),
                () -> assertEquals(1L, repairResult.getId()),
                () -> assertEquals(10L, repairResult.getRequestId()),
                () -> assertEquals(new BigDecimal("7500.00"), repairResult.getPrice())
        );
        verify(resultRepository).getRepairResultByRequestId(10L);
    }

    @Test
    @DisplayName("Получение несуществующего результата ремонта")
    public void failedGetRepairResult() {
        given(resultRepository.getRepairResultByRequestId(999L)).willReturn(Optional.empty());

        var exception = assertThrows(RepairResultNotFoundException.class, () -> service.getRepairResultById(999L));
        assertEquals("Результат ремонта отсутствует", exception.getMessage());
        verify(resultRepository).getRepairResultByRequestId(999L);
    }

    @Test
    @DisplayName("Завершение несуществующего ремонта")
    public void failedProcessNotFoundRepairRequestToCompleted() {
        given(requestRepository.findById(999L)).willReturn(Optional.empty());

        var exception = assertThrows(RepairRequestNotFoundException.class, () -> service.moveRequestToCompleted(999L,
                new RepairResultRequest("desc", BigDecimal.ZERO)));
        assertEquals("Заявка отсутствует", exception.getMessage());
        verify(requestRepository).findById(999L);
        verify(requestRepository, never()).moveRequestToCompleted(anyLong());
        verify(resultRepository, never()).save(any());
    }

    @Test
    @DisplayName("Завершение еще не начатого ремонта")
    public void failedProcessNotInProgressRequestToCompleted() {
        given(requestRepository.findById(1L)).willReturn(Optional.of(
                new RepairRequest(
                        1L,
                        "Иван Иванов",
                        "ivan@example.com",
                        "iPhone 5S",
                        "Не работает динамик",
                        RepairStatus.NEW
                )
        ));

        var exception = assertThrows(InvalidRepairStatusException.class, () -> service.moveRequestToCompleted(1L,
                new RepairResultRequest("desc", BigDecimal.ZERO)));
        assertEquals("Ремонт еще не начат", exception.getMessage());
        verify(requestRepository, never()).moveRequestToCompleted(anyLong());
        verify(resultRepository, never()).save(any());
    }

    @Test
    @DisplayName("Повторное завершение ремонта")
    public void failedProcessCompletedRequestToCompleted() {
        given(requestRepository.findById(1L)).willReturn(Optional.of(
                new RepairRequest(
                        1L,
                        "Иван Иванов",
                        "ivan@example.com",
                        "iPhone 5S",
                        "Не работает динамик",
                        RepairStatus.COMPLETED
                )
        ));

        var exception = assertThrows(InvalidRepairStatusException.class, () -> service.moveRequestToCompleted(1L,
                new RepairResultRequest("desc", BigDecimal.ZERO)));
        assertEquals("Ремонт уже завершён", exception.getMessage());
        verify(requestRepository, never()).moveRequestToCompleted(anyLong());
        verify(resultRepository, never()).save(any());
    }

    @Test
    @DisplayName("Завершение ремонта с отрицательной стоимостью")
    public void failedProcessRequestToCompletedWithMinusPrice() {
        given(requestRepository.findById(1L)).willReturn(Optional.of(
                new RepairRequest(
                        1L,
                        "Иван Иванов",
                        "ivan@example.com",
                        "iPhone 5S",
                        "Не работает динамик",
                        RepairStatus.IN_PROGRESS
                )
        ));

        var exception = assertThrows(InvalidRepairResultException.class, () -> service.moveRequestToCompleted(1L,
                new RepairResultRequest(
                        "Заменили динамики",
                        new BigDecimal("-500")
                )));
        assertEquals("Отрицательная стоимость", exception.getMessage());
        verify(requestRepository, never()).moveRequestToCompleted(anyLong());
        verify(resultRepository, never()).save(any());
    }

    @Test
    @DisplayName("Успешное завершение ремонта")
    public void successfulProcessedRepairRequestToCompleted() {
        given(requestRepository.findById(1L)).willReturn(Optional.of(
                new RepairRequest(
                        1L,
                        "Иван Иванов",
                        "ivan@example.com",
                        "iPhone 5S",
                        "Не работает динамик",
                        RepairStatus.IN_PROGRESS
                )
        ));
        given(resultRepository.save(any())).willReturn(new RepairResult(
                12L,
                1L,
                "Замена динамика",
                new BigDecimal("8500.00")
        ));

        RepairResult result = service.moveRequestToCompleted(1L, new RepairResultRequest(
                "Замена динамика",
                new BigDecimal("8500.00")
        ));

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(12L, result.getId()),
                () -> assertEquals(1L, result.getRequestId()),
                () -> assertEquals(new BigDecimal("8500.00"), result.getPrice())
        );
        verify(requestRepository).findById(1L);
        verify(requestRepository).moveRequestToCompleted(1L);
        verify(resultRepository).save(any());
    }
}
