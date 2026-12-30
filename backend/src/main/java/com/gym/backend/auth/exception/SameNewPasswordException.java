package com.gym.backend.auth.exception;

public class SameNewPasswordException extends RuntimeException {
    public SameNewPasswordException() {
        super("New password can't be the same as the old one");
    }
}
