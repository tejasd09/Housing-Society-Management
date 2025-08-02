package com.societyManagement.exception;

public class RoleLimitExceededException extends RuntimeException{
    public RoleLimitExceededException(String message) {
        super(message);
    }
}
