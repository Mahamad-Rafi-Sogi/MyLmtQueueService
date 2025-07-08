package com.sabre.lmt.service;

import com.sabre.lmt.dto.EnqueueRequest;
import com.sabre.lmt.dto.LmtQueueDto;
import com.sabre.lmt.model.LmtQueue;
import com.sabre.lmt.model.QueueState;

import java.util.UUID;

public interface LmtQueueService {
    void enqueue(EnqueueRequest request);
    LmtQueue retrieve(String lniata);
    void dequeue(UUID elementId);
    void changeState(String lniata, QueueState state);

    void dequeueHead(String lniata);

    void dequeueHead2(String lniata);

    void dequeueElement(String lniata, UUID elementId);

    LmtQueue createLniata(LmtQueueDto dto);

    void deleteLniata(String lniata);

    LmtQueue configureLniata(String lniata, LmtQueueDto dto);
}