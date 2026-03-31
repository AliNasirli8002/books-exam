package com.example.booksexam.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReservationResponseDto {
    private Long id;
    private String userName;
    private String movieTitle;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
}