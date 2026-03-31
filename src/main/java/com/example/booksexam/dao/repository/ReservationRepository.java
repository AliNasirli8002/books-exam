package com.example.booksexam.dao.repository;

import com.example.booksexam.dao.entity.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
    long countByUserIdAndStatus(Long userId, String status);
    List<ReservationEntity> findAllByStatusAndCreatedAtBefore(String status, LocalDateTime dateTime);
}