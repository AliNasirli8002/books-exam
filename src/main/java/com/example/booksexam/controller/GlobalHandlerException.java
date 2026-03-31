package com.example.booksexam.controller;

import com.example.booksexam.dto.ErrorResponse;
import com.example.booksexam.exception.LimitExceededException;
import com.example.booksexam.exception.NoSeatsAvailableException;
import com.example.booksexam.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestControllerAdvice
public class GlobalHandlerException {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(NOT_FOUND)
    public ErrorResponse handleException(ResourceNotFoundException e) {
        return new ErrorResponse("resource.not.found", e.getMessage());
    }

    @ExceptionHandler(NoSeatsAvailableException.class)
    @ResponseStatus(BAD_REQUEST)
    public ErrorResponse handleException(NoSeatsAvailableException e) {
        return new ErrorResponse("no.seats.available", e.getMessage());
    }

    @ExceptionHandler(LimitExceededException.class)
    @ResponseStatus(BAD_REQUEST)
    public ErrorResponse handleException(LimitExceededException e) {
        return new ErrorResponse("limit.exceeded", e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(BAD_REQUEST)
    public ErrorResponse handleException(IllegalStateException e) {
        return new ErrorResponse("invalid.state", e.getMessage());
    }

    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(FORBIDDEN)
    public ErrorResponse handleException(SecurityException e) {
        return new ErrorResponse("access.denied", e.getMessage());
    }
}