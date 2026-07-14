package com.tmsserver.adapter.exception;

public class NotFoundError extends RuntimeException{
    public NotFoundError(String message) {
        super(message);
    }

    public NotFoundError() {
        super();
    }
}
