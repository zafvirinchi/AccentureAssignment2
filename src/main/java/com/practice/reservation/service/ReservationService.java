package com.practice.reservation.service;

import com.practice.reservation.dto.request.ReservationRequest;
import com.practice.reservation.dto.response.ReservationResponse;

public interface ReservationService {

    ReservationResponse reserve(ReservationRequest request);
}
