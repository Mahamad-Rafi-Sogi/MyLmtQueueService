package com.sabre.lmt.controller;

import com.sabre.lmt.exception.QueueStoppedException;
import com.sabre.lmt.model.LmtQueue;
import com.sabre.lmt.model.LmtQueueElement;
import com.sabre.lmt.model.QueueState;
import com.sabre.lmt.service.LmtQueueService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LmtQueueController.class)
class LmtQueueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @SuppressWarnings("removal")
    @MockBean
    private LmtQueueService service;

    @Test
    void greeting_returnsWelcome() throws Exception {
        mockMvc.perform(get("/api/v1/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Welcome Rafi"))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void enqueue_validRequest_returnsOk() throws Exception {
        String json = "{\"lniata\":\"ABC123\",\"data\":\"testdata\"}";
        mockMvc.perform(post("/api/v1/enqueue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Enqueued successfully"))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void retrieve_found_returnsDto() throws Exception {
        LmtQueue queue = new LmtQueue();
        queue.setLniata("ABC123");
        queue.setState(QueueState.ACTIVE);
        queue.setPrinterGatewayUrl("url");
        LmtQueueElement head = new LmtQueueElement();
        head.setId(UUID.randomUUID());
        queue.setHead(head);
        queue.setTail(head);

        Mockito.when(service.retrieve("ABC123")).thenReturn(queue);

        mockMvc.perform(get("/api/v1/retrieve/ABC123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lniata").value("ABC123"));
    }

    @Test
    void dequeue_withElementId_success() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/dequeue/ABC123")
                        .param("elementId", id.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Dequeued elementId successfully"))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void dequeueHead_success() throws Exception {
        mockMvc.perform(post("/api/v1/dequeue/ABC123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Dequeued head successfully"))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void dequeueHead_queueStopped_returns423() throws Exception {
        Mockito.doThrow(new QueueStoppedException("Queue is in stopped status"))
                .when(service).dequeueHead2("ABC123");

        mockMvc.perform(post("/api/v1/dequeue/ABC123"))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.message").value("Queue is in stopped status"));
    }

    @Test
    void dequeueHead_notFound_returns404() throws Exception {
        Mockito.doThrow(new NoSuchElementException("ID not found"))
                .when(service).dequeueHead2("ABC123");

        mockMvc.perform(post("/api/v1/dequeue/ABC123"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("ID not found"));
    }

    @Test
    void changeState_success_returnsOk() throws Exception {
        String json = "{\"lniata\":\"ABC123\",\"state\":\"ACTIVE\"}";
        mockMvc.perform(post("/api/v1/state-change")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Status updated successfully"))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void createQueue_success_returnsOk() throws Exception {
        String json = "{\"lniata\":\"ABC123\"}";
        mockMvc.perform(post("/api/v1/provision/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Lniata created successfully"))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void deleteQueue_success_returnsOk() throws Exception {
        String json = "{\"lniata\":\"ABC123\"}";
        mockMvc.perform(delete("/api/v1/provision/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Lniata deleted successfully"))
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    void configureQueue_success_returnsOk() throws Exception {
        String json = "{\"lniata\":\"ABC123\",\"printerGatewayUrl\":\"https://www.something.com\",\"state\":\"ACTIVE\"}";
        mockMvc.perform(put("/api/v1/provision/configure")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Lniata configured successfully"))
                .andExpect(jsonPath("$.status").value(200));
    }
}