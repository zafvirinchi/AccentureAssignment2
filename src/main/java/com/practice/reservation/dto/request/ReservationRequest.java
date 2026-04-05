package com.practice.reservation.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ReservationRequest {

    @NotBlank(message = "sku is required")
    private String sku;

    @NotNull(message = "quantity is required")
    @Min(value = 1, message = "quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "customerId is required")
    private Long customerId;

    public ReservationRequest() {
    }

    public ReservationRequest(String sku, Integer quantity, Long customerId) {
        this.sku = sku;
        this.quantity = quantity;
        this.customerId = customerId;
    }

}
