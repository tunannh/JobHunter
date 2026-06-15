package com.atuan.JobHunter.util.exceptionHandler;

public class NotExistsException extends RuntimeException {
    public NotExistsException() {
    }

    public NotExistsException(String message) {
        super(message);
    }
}
