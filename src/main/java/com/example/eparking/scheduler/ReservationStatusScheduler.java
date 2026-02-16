package com.example.eparking.scheduler;

import com.example.eparking.domain.enums.ReservationStatus;
import com.example.eparking.domain.parking.Reservation;
import com.example.eparking.service.parking.ReservationService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservationStatusScheduler {
    private final ReservationService reservationService;

    @Autowired
    public ReservationStatusScheduler(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // runs every minute
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void completePastReservations() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> due = reservationService.findConfirmedBefore(now);

        for (Reservation r : due) {
            reservationService.updateStatus(r.getId(), ReservationStatus.COMPLETED);
        }
    }
}