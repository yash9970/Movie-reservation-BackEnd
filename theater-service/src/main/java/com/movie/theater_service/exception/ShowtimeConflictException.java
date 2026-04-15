package com.movie.theater_service.exception;

public class ShowtimeConflictException extends RuntimeException {
    public ShowtimeConflictException(String message) {
        super(message);
    }
}