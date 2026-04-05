package com.practice.reservation.controller;

import com.practice.reservation.dto.request.ReservationRequest;
import com.practice.reservation.dto.response.ReservationResponse;
import com.practice.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/reserve")
    public ResponseEntity<ReservationResponse> reserve(@Valid @RequestBody ReservationRequest request) {
        // TODO:
        // Call service and return ResponseEntity.ok(...)
        ReservationResponse response = reservationService.reserve(request);

        return ResponseEntity.ok(response);

    }
}
