package com.kapitalbank.sms.exception;

/**
 * Base exception for all SMS-related errors.
 *
 * This is a runtime exception to avoid forcing clients to handle checked exceptions.
 * Specific error types should extend this base exception.
 */
public class SmsException extends RuntimeException {

    public SmsException(String message) {
        super(message);
    }

    public SmsException(String message, Throwable cause) {
        super(message, cause);
    }
}
