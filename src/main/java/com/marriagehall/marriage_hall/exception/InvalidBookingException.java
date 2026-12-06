package com.marriagehall.marriage_hall.exception;

/** Business-rule violation, mapped to HTTP 400. */
public class InvalidBookingException extends RuntimeException {
    public InvalidBookingException(String message) {
        super(message);
    }
}
