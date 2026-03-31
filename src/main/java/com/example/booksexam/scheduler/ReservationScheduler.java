package com.example.booksexam.scheduler;

import com.example.booksexam.service.MovieReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationScheduler {

    private final MovieReservationService movieReservationService;

    @Scheduled(fixedRate = 600000)
    public void cleanupExpiredReservations() {
        movieReservationService.autoDeleteExpiredReservations();
    }
}