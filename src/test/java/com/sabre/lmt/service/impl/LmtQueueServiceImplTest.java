package com.sabre.lmt.service.impl;

import com.sabre.lmt.dto.EnqueueRequest;
import com.sabre.lmt.dto.LmtQueueDto;
import com.sabre.lmt.exception.QueueEmptyException;
import com.sabre.lmt.exception.QueueStoppedException;
import com.sabre.lmt.model.LmtQueue;
import com.sabre.lmt.model.LmtQueueElement;
import com.sabre.lmt.model.QueueState;
import com.sabre.lmt.repository.LmtQueueElementRepository;
import com.sabre.lmt.repository.LmtQueueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LmtQueueServiceImplTest {

    @InjectMocks
    private LmtQueueServiceImpl service;

    @Mock
    private LmtQueueRepository queueRepo;

    @Mock
    private LmtQueueElementRepository elementRepo;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void enqueue_shouldAddElement_whenQueueIsActive() {
        EnqueueRequest req = new EnqueueRequest();
        req.setLniata("ABC123");
        req.setData("D1");
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        queue.setState(QueueState.ACTIVE);

        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));
        when(elementRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(queueRepo.save(any())).thenReturn(queue);

        assertDoesNotThrow(() -> service.enqueue(req));
    }

    @Test
    void enqueue_shouldThrow_whenQueueIsStopped() {
        EnqueueRequest req = new EnqueueRequest();
        req.setLniata("ABC123");
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        queue.setState(QueueState.STOPPED);

        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));

        assertThrows(QueueStoppedException.class, () -> service.enqueue(req));
    }

    @Test
    void retrieve_shouldReturnQueue_whenExists() {
        LmtQueue queue = new LmtQueue();
        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));
        assertEquals(queue, service.retrieve("ABC123"));
    }

    @Test
    void dequeue_shouldRemoveElement_whenExists() {
        UUID id = UUID.randomUUID();
        LmtQueueElement element = new LmtQueueElement();
        element.setId(id);
        element.setLniata("ABC123");
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        queue.setHead(element);
        queue.setTail(element);

        when(elementRepo.findById(id)).thenReturn(Optional.of(element));
        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));

        assertDoesNotThrow(() -> service.dequeue(id));
    }

    @Test
    void dequeueHead_shouldThrow_whenQueueIsStopped() {
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        queue.setState(QueueState.STOPPED);

        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));

        assertThrows(QueueStoppedException.class, () -> service.dequeueHead("ABC123"));
    }

    @Test
    void changeState_shouldUpdateQueueState() {
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        queue.setState(QueueState.ACTIVE);

        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));
        when(queueRepo.save(any())).thenReturn(queue);

        service.changeState("ABC123", QueueState.HELD);
        assertEquals(QueueState.HELD, queue.getState());
    }

    @Test
    void createLniata_shouldSaveQueue() {
        LmtQueueDto dto = new LmtQueueDto();
        dto.setLniata("ABC123");
        dto.setPrinterGatewayUrl("http://test");
        dto.setState("ACTIVE");

        LmtQueue queue = new LmtQueue();
        when(queueRepo.save(any())).thenReturn(queue);

        assertNotNull(service.createLniata(dto));
    }

    @Test
    void deleteLniata_shouldDeleteQueue() {
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));
        doNothing().when(queueRepo).delete(queue);

        assertDoesNotThrow(() -> service.deleteLniata("ABC123"));
    }

    @Test
    void configureLniata_shouldUpdatePrinterGatewayUrlAndState() {
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        queue.setPrinterGatewayUrl("old");
        queue.setState(QueueState.ACTIVE);

        LmtQueueDto dto = new LmtQueueDto();
        dto.setPrinterGatewayUrl("new");
        dto.setState("HELD");

        when(queueRepo.findByLniata("ABC123")).thenReturn(Optional.of(queue));
        when(queueRepo.save(any())).thenReturn(queue);

        LmtQueue updated = service.configureLniata("ABC123", dto);
        assertEquals("new", updated.getPrinterGatewayUrl());
        assertEquals(QueueState.HELD, updated.getState());
    }
}