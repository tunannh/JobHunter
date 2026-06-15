package com.atuan.JobHunter.util.exceptionHandler;

public class IdInvalidException extends RuntimeException {
    public IdInvalidException() {
    }

    public IdInvalidException(String message) {
        super(message);
    }
}
