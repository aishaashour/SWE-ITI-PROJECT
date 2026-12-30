package com.gym.backend.auth.exception;

public class EmailNotFoundException extends RuntimeException {

    public EmailNotFoundException() {
        super("Email doesn't exist !");
    }
}
