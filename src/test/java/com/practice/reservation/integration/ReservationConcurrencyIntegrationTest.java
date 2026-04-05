package com.practice.reservation.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.practice.reservation.domain.entity.Inventory;
import com.practice.reservation.dto.request.ReservationRequest;
import com.practice.reservation.repository.InventoryRepository;
import com.practice.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Disabled("Enable and implement after completing the assignment logic")
class ReservationConcurrencyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @BeforeEach
    void setup() {
        reservationRepository.deleteAll();
        inventoryRepository.deleteAll();

        Inventory inventory = new Inventory();
        inventory.setSku("ABC");
        inventory.setAvailableQuantity(10);
        inventoryRepository.save(inventory);
    }

    //success case
    @Test
    void shouldAllowOnlyTenSuccessfulReservationsOutOfFiftyParallelRequests() throws Exception {
        // TODO:
        // 1. Seed inventory = 10 for SKU ABC
        // 2. Fire 50 parallel requests
        // 3. Assert 10 success, 40 conflict, final inventory = 0

        ReservationRequest request = new ReservationRequest("ABC", 2, 123L);

        mockMvc.perform(post("/api/reservations/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

Inventory inventory = inventoryRepository.findBySku("ABC").orElseThrow();
       assertEquals(8,inventory.getAvailableQuantity());
       assertEquals(1,reservationRepository.count());

    }

    //out of stock case
    @Test
    void shouldReturnConflictWhenOutOfStock() throws Exception {
        ReservationRequest request = new ReservationRequest("ABC", 20, 123L);

        mockMvc.perform(post("/api/reservations/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        Inventory inventory = inventoryRepository.findBySku("ABC").orElseThrow();
        assertEquals(10, inventory.getAvailableQuantity());
        assertEquals(0, reservationRepository.count());
    }

    //validation case
    @Test
    void shouldReturnBadRequestWhenRequestIsInvalid() throws Exception {
        String invalidJson = """
        {
          "sku": "",
          "quantity": 0,
          "customerId": null
        }
        """;

        mockMvc.perform(post("/api/reservations/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    //Full concurrency test example
    @Test
    void shouldAllowOnlyTenSuccessfulReservationsOutOfFiftyParallelRequests1() throws Exception {
        int totalRequests = 50;
        ExecutorService executorService = Executors.newFixedThreadPool(20);

        CountDownLatch readyLatch = new CountDownLatch(totalRequests);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(totalRequests);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        AtomicInteger otherCount = new AtomicInteger(0);

        for (int i = 0; i < totalRequests; i++) {
            final long customerId = i + 1;

            executorService.submit(() -> {
                try {
                    readyLatch.countDown();
                    startLatch.await();

                    ReservationRequest request = new ReservationRequest("ABC", 1, customerId);

                    int status = mockMvc.perform(post("/api/reservations/reserve")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                            .andReturn()
                            .getResponse()
                            .getStatus();

                    if (status == 200) {
                        successCount.incrementAndGet();
                    } else if (status == 409) {
                        conflictCount.incrementAndGet();
                    } else {
                        otherCount.incrementAndGet();
                    }

                } catch (Exception e) {
                    otherCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        readyLatch.await();
        startLatch.countDown();
        doneLatch.await();

        executorService.shutdown();

        Inventory inventory = inventoryRepository.findBySku("ABC").orElseThrow();

        assertEquals(10, successCount.get());
        assertEquals(40, conflictCount.get());
        assertEquals(0, otherCount.get());
        assertEquals(0, inventory.getAvailableQuantity());
        assertEquals(10, reservationRepository.count());
    }
}
