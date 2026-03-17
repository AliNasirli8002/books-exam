package com.example.booksexam.dao.repository;

import com.example.booksexam.dao.entity.ReservationEntity;
import com.example.booksexam.dao.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
    long countByUserAndStatusIn(UserEntity user, List<String> statuses);
    List<ReservationEntity> findByStatusAndCreatedAtBefore(String status, LocalDateTime threshold);
}