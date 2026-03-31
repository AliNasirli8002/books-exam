package com.example.booksexam.controller;

import com.example.booksexam.dto.ReservationRequestDto;
import com.example.booksexam.dto.ReservationResponseDto;
import com.example.booksexam.service.MovieReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/movie-system")
public class MovieController {

    private final MovieReservationService movieReservationService;

    public MovieController(MovieReservationService movieReservationService) {
        this.movieReservationService = movieReservationService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<ReservationResponseDto> createReservation(@RequestBody ReservationRequestDto request) {
        ReservationResponseDto response = movieReservationService.createReservation(
                request.getUserId(),
                request.getMovieId()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reservations/{id}/approve")
    public ResponseEntity<Void> approveReservation(
            @PathVariable Long id,
            @RequestHeader("X-Admin-User-Id") Long adminId) {
        movieReservationService.approveReservation(id, adminId);
        return ResponseEntity.ok().build();
    }
}