package com.gotogether.exception;

public class ProfileNotFoundException extends RuntimeException {
    public ProfileNotFoundException(String id) {
        super("Profile not found: " + id);
    }
}