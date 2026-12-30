package com.gym.backend.auth.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException() {
        super("An account with the same email already exists");
    }
}
