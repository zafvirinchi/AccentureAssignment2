package com.practice.reservation.service;

import com.practice.reservation.domain.entity.Inventory;
import com.practice.reservation.domain.entity.Reservation;
import com.practice.reservation.domain.entity.ReservationStatus;
import com.practice.reservation.dto.request.ReservationRequest;
import com.practice.reservation.dto.response.ReservationResponse;
import com.practice.reservation.exception.OutOfStockException;
import com.practice.reservation.exception.ResourceNotFoundException;
import com.practice.reservation.mapper.ReservationMapper;
import com.practice.reservation.repository.InventoryRepository;
import com.practice.reservation.repository.ReservationRepository;
import com.practice.reservation.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ReservationRepository reservationRepository;

    private ReservationServiceImpl reservationService;


    private Clock clock;

    @BeforeEach
    void setUp() {

        clock = Clock.systemDefaultZone();

        reservationService =
                new ReservationServiceImpl(
                        inventoryRepository,
                        reservationRepository,
                        clock

                );
    }


    @Test
    void shouldReserveSuccessfullyWhenStockIsAvailable(){

        ReservationRequest request = new ReservationRequest("ABC", 2, 123L);

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setSku("ABC");
        inventory.setAvailableQuantity(10);

        Reservation savedReservation = new Reservation();
        savedReservation.setId(100L);
        savedReservation.setSku("ABC");
        savedReservation.setQuantity(2);
        savedReservation.setCustomerId(123L);
        savedReservation.setStatus(ReservationStatus.RESERVED);
        savedReservation.setCreatedAt(LocalDateTime.now());

        when(inventoryRepository.findBySkuForUpdate("ABC"))
                .thenReturn(Optional.of(inventory));

        when(reservationRepository.save(any(Reservation.class)))
                .thenReturn(savedReservation);

        ReservationResponse response = reservationService.reserve(request);

        assertNotNull(response);
        assertEquals("ABC",response.getSku());
        assertEquals(2, response.getQuantity());
        assertEquals(123L, response.getCustomerId());
        assertEquals(ReservationStatus.RESERVED, response.getStatus());

        assertEquals(8,inventory.getAvailableQuantity());

        verify(inventoryRepository).findBySkuForUpdate("ABC");
        verify(reservationRepository).save(any(Reservation.class));

//        Why never().save(any()) is better here
//
//        Because it matches your actual implementation style:
//
//        inventory loaded with lock
//        field updated
//        JPA dirty checking persists change later
//
//        So the test now verifies the real behavior instead of forcing another style.
        verify(inventoryRepository,never()).save(any());
    }

    //Unit test for out-of-stock
    @Test
    void shouldThrowOutOfStockWhenInventoryIsInsufficient() {
        ReservationRequest request = new ReservationRequest("ABC", 5, 123L);

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setSku("ABC");
        inventory.setAvailableQuantity(2);

        when(inventoryRepository.findBySkuForUpdate("ABC"))
                .thenReturn(Optional.of(inventory));

        OutOfStockException exception = assertThrows(
                OutOfStockException.class,
                () -> reservationService.reserve(request)
        );

        assertTrue(exception.getMessage().contains("Out of stock"));

        verify(inventoryRepository).findBySkuForUpdate("ABC");
        verify(reservationRepository, never()).save(any());
        verify(inventoryRepository, never()).save(any());
    }

    //Unit test for invalid SKU
    @Test
    void shouldThrowResourceNotFoundWhenSkuDoesNotExist() {
        ReservationRequest request = new ReservationRequest("XYZ", 1, 123L);

        when(inventoryRepository.findBySkuForUpdate("XYZ"))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> reservationService.reserve(request)
        );

        assertTrue(exception.getMessage().contains("Invalid sku"));

        verify(inventoryRepository).findBySkuForUpdate("XYZ");
        verify(reservationRepository, never()).save(any());
    }

}
