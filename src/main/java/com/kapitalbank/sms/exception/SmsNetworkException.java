package com.kapitalbank.sms.exception;

/**
 * Exception thrown when a network error occurs while communicating with the API.
 *
 * Examples:
 * - Connection timeout
 * - Read timeout
 * - Network unavailable
 */
public class SmsNetworkException extends SmsException {

    public SmsNetworkException(String message) {
        super(message);
    }

    public SmsNetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
