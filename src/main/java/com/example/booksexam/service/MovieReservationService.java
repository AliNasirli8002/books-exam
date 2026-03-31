package com.example.booksexam.service;

import com.example.booksexam.dto.ReservationResponseDto;
import com.example.booksexam.dao.entity.MovieEntity;
import com.example.booksexam.dao.entity.ReservationEntity;
import com.example.booksexam.dao.entity.UserEntity;
import com.example.booksexam.exception.LimitExceededException;
import com.example.booksexam.exception.NoSeatsAvailableException;
import com.example.booksexam.exception.ResourceNotFoundException;
import com.example.booksexam.dao.repository.MovieRepository;
import com.example.booksexam.dao.repository.ReservationRepository;
import com.example.booksexam.dao.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovieReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    public MovieReservationService(ReservationRepository reservationRepository, UserRepository userRepository, MovieRepository movieRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
    }

    @Transactional
    public ReservationResponseDto createReservation(Long userId, Long movieId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        MovieEntity movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        // Business Logic Validations
        if (!user.isActive()) {
            throw new IllegalStateException("User account is inactive");
        }

        if (movie.getAvailableSeats() <= 0) {
            throw new NoSeatsAvailableException("No seats available");
        }

        long approvedCount = reservationRepository.countByUserIdAndStatus(userId, "APPROVED");
        if (approvedCount >= 5) {
            throw new LimitExceededException("User has reached the max amount of reservations");
        }

        // Create Entity
        ReservationEntity reservation = new ReservationEntity();
        reservation.setUser(user);
        reservation.setMovie(movie);
        reservation.setStatus("PENDING");
        reservation.setCreatedAt(LocalDateTime.now());

        ReservationEntity saved = reservationRepository.save(reservation);
        return mapToResponseDto(saved);
    }

    @Transactional
    public void approveReservation(Long reservationId, Long adminId) {
        UserEntity admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));

        if (!"ADMIN".equals(admin.getRole())) {
            throw new SecurityException("Cannot approve reservations");
        }

        ReservationEntity reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        MovieEntity movie = reservation.getMovie();
        if (movie.getAvailableSeats() <= 0) {
            throw new NoSeatsAvailableException("Movie is sold out");
        }

        reservation.setStatus("APPROVED");
        reservation.setApprovedAt(LocalDateTime.now());
        movie.setAvailableSeats(movie.getAvailableSeats() - 1);

        movieRepository.save(movie);
        reservationRepository.save(reservation);
    }

    @Scheduled(fixedRate = 600000)
    @Transactional
    public void autoDeleteExpiredReservations() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<ReservationEntity> expired = reservationRepository
                .findAllByStatusAndCreatedAtBefore("PENDING", oneHourAgo);

        reservationRepository.deleteAll(expired);
    }

    private ReservationResponseDto mapToResponseDto(ReservationEntity entity) {
        ReservationResponseDto dto = new ReservationResponseDto();
        dto.setId(entity.getId());
        dto.setUserName(entity.getUser().getName());
        dto.setMovieTitle(entity.getMovie().getTitle());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setApprovedAt(entity.getApprovedAt());
        return dto;
    }
}