package com.practice.reservation.dto.response;

import com.practice.reservation.domain.entity.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReservationResponse {

    private Long id;
    private String sku;
    private Integer quantity;
    private Long customerId;
    private ReservationStatus status;
    private LocalDateTime createdAt;


    }
