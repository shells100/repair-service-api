package com.example.repairserviceapi.service;

import com.example.repairserviceapi.exception.InvalidRepairStatusException;
import com.example.repairserviceapi.exception.InvalidRequestArgumentsException;
import com.example.repairserviceapi.exception.RepairRequestNotFoundException;
import com.example.repairserviceapi.model.RepairCreateRequest;
import com.example.repairserviceapi.model.RepairRequest;
import com.example.repairserviceapi.model.RepairStatus;
import com.example.repairserviceapi.repository.RepairRequestRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RepairServiceTests {
    @Mock
    private RepairRequestRepository requestRepository;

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
}
