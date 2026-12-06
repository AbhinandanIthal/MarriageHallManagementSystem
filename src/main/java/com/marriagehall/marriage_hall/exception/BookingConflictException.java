package com.marriagehall.marriage_hall.exception;

/** Hall already booked on the requested date, mapped to HTTP 409. */
public class BookingConflictException extends RuntimeException {
    public BookingConflictException(String message) {
        super(message);
    }
}
