package com.gotogether.exception;

public class TripNotFoundException extends RuntimeException {
    public TripNotFoundException(String id) {
        super("Trip not found: " + id);
    }
}