package com.practice.reservation.repository;

import com.practice.reservation.domain.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Intentionally empty for now.
}
