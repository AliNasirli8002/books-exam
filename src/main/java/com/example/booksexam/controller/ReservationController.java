package com.example.booksexam.controller;

import com.example.booksexam.dto.ReservationRequestDto;
import com.example.booksexam.dto.ReservationResponseDto;
import com.example.booksexam.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponseDto> createReservation(@RequestBody ReservationRequestDto request) {
        ReservationResponseDto response = reservationService.createReservation(request.getUserId(), request.getBookId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approveReservation(
            @PathVariable Long id,
            @RequestHeader("X-Admin-User-Id") Long adminId) {
        reservationService.approveReservation(id, adminId);
        return ResponseEntity.ok().build();
    }
}