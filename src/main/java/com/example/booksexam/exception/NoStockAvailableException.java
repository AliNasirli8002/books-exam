package com.example.booksexam.exception;

public class NoStockAvailableException extends RuntimeException {
    public NoStockAvailableException(String message) { super(message); }
}