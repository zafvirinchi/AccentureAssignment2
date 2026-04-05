package com.practice.reservation.mapper;

import com.practice.reservation.domain.entity.Reservation;
import com.practice.reservation.dto.response.ReservationResponse;
import org.springframework.stereotype.Component;

@Component
public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static ReservationResponse toResponse(Reservation reservation) {
        if (reservation == null) {
            return null;
        }

        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setSku(reservation.getSku());
        response.setQuantity(reservation.getQuantity());
        response.setCustomerId(reservation.getCustomerId());
        response.setStatus(reservation.getStatus());
        response.setCreatedAt(reservation.getCreatedAt());
        return response;
    }
}
