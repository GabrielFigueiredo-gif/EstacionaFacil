package com.estaciona.smart.infra;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
