package com.example.booksexam.dto;

import lombok.Data;

@Data
public class ReservationRequestDto {
    private Long userId;
    private Long movieId;
}