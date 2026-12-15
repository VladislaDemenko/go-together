package com.gotogether.exception;

public class RequestNotFoundException extends RuntimeException {
    public RequestNotFoundException(String id) {
        super("Request not found: " + id);
    }
}