package com.tmsserver.adapter.exception;

import jakarta.annotation.Nullable;

public class ServerError extends RuntimeException{
    private Integer code;

    public ServerError(String message, @Nullable Integer code) {
        super(message);
        this.code = code;
    }
}
