package com.example.booksexam.scheduler;

import com.example.booksexam.dao.entity.BookEntity;
import com.example.booksexam.dao.entity.ReservationEntity;
import com.example.booksexam.dao.repository.BookRepository;
import com.example.booksexam.dao.repository.ReservationRepository;
import com.example.booksexam.service.ReservationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservationScheduler {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;

    public ReservationScheduler(ReservationRepository reservationRepository, BookRepository bookRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
    }

    @Scheduled(fixedRate = 300000)
    @Transactional
    public void deleteExpiredReservations() {
        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);

        List<ReservationEntity> expired = reservationRepository.findByStatusAndCreatedAtBefore(ReservationService.STATUS_PENDING, twoHoursAgo);

        for (ReservationEntity reservation : expired) {
            BookEntity book = reservation.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookRepository.save(book);
        }

        reservationRepository.deleteAll(expired);
    }
}