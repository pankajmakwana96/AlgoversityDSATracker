package com.dsaprep.api.exception;

/**
 * Exception thrown when the request is malformed or invalid
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
