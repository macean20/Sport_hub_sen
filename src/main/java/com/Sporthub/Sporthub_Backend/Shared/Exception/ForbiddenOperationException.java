package com.Sporthub.Sporthub_Backend.Shared.Exception;

public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
