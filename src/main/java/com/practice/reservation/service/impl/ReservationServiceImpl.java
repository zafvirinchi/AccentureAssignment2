package com.practice.reservation.service.impl;

import com.practice.reservation.domain.entity.Inventory;
import com.practice.reservation.domain.entity.Reservation;
import com.practice.reservation.domain.entity.ReservationStatus;
import com.practice.reservation.dto.request.ReservationRequest;
import com.practice.reservation.dto.response.ReservationResponse;
import com.practice.reservation.exception.ResourceNotFoundException;
import com.practice.reservation.mapper.ReservationMapper;
import com.practice.reservation.repository.InventoryRepository;
import com.practice.reservation.repository.ReservationRepository;
import com.practice.reservation.service.ReservationService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class ReservationServiceImpl implements ReservationService {
    private final Clock clock;

    private final InventoryRepository inventoryRepository;
    private final ReservationRepository reservationRepository;



    public ReservationServiceImpl(
            InventoryRepository inventoryRepository,
            ReservationRepository reservationRepository,
            Clock clock
            ) {

        this.inventoryRepository = inventoryRepository;
        this.reservationRepository = reservationRepository;
        this.clock = clock;

    }



    @Transactional
    @Override
    public ReservationResponse reserve(ReservationRequest request) {
        // TODO:
        // 1. Add @Transactional
        // 2. Load inventory row with pessimistic write lock
        // 3. Validate stock availability
        // 4. Decrement stock
        // 5. Persist reservation
        // 6. Return ReservationResponse

      Inventory inventory = inventoryRepository.findBySkuForUpdate(request.getSku())
                .orElseThrow(()->new ResourceNotFoundException("Invalid sku"+request.getSku()));

      inventory.reserve(request.getQuantity());

        //inventoryRepository.save(inventory); //If Inventory is a managed JPA entity inside the transaction, JPA dirty checking will update it automatically.

        Reservation reservation = new Reservation();
        reservation.setSku(request.getSku());
        reservation.setQuantity(request.getQuantity());
        reservation.setCustomerId(request.getCustomerId());
        reservation.setStatus(ReservationStatus.RESERVED);
        reservation.setCreatedAt(LocalDateTime.now(clock));

      Reservation savedReservation =  reservationRepository.save(reservation);

      return ReservationMapper.toResponse(savedReservation);
    }
}
