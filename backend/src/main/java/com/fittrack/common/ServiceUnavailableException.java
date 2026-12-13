package com.fittrack.common;

/** Thrown when an optional feature (such as photo estimates) is not configured. */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
