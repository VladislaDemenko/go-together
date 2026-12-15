package com.gotogether.exception;

public class TripUnavailableException extends RuntimeException {
    public TripUnavailableException(String message) {
        super(message);
    }
}