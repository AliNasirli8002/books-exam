package com.example.booksexam.service;

import com.example.booksexam.dao.entity.*;
import com.example.booksexam.dao.repository.*;
import com.example.booksexam.dto.ReservationResponseDto;
import com.example.booksexam.exception.LimitExceededException;
import com.example.booksexam.exception.NoStockAvailableException;
import com.example.booksexam.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository r, BookRepository b, UserRepository u) {
        this.reservationRepository = r;
        this.bookRepository = b;
        this.userRepository = u;
    }

    @Transactional
    public ReservationResponseDto createReservation(Long userId, Long bookId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        BookEntity book = bookRepository.findById(bookId).orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (!user.getActive()) throw new IllegalStateException("User inactive");
        if (book.getAvailableCopies() <= 0) throw new NoStockAvailableException("Out of stock");
        long activeCount = reservationRepository.countByUserAndStatusIn(user, List.of("PENDING", "APPROVED"));
        if (activeCount >= 3) throw new LimitExceededException("Limit of 3 books reached");
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        ReservationEntity res = new ReservationEntity();
        res.setUser(user);
        res.setBook(book);
        res.setStatus("PENDING");
        res.setCreatedAt(LocalDateTime.now());
        res = reservationRepository.save(res);

        return new ReservationResponseDto(
                res.getId(),
                book.getTitle(),
                res.getStatus(),
                res.getCreatedAt()
        );
    }

    @Transactional
    public void approveReservation(Long resId, Long adminId) {
        UserEntity admin = userRepository.findById(adminId).orElseThrow();
        if (!"ADMIN".equals(admin.getRole())) throw new SecurityException("User not admin");

        ReservationEntity res = reservationRepository.findById(resId).orElseThrow();
        res.setStatus("APPROVED");
        reservationRepository.save(res);
    }
}