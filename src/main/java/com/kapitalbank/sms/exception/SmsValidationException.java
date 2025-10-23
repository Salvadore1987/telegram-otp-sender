package com.kapitalbank.sms.exception;

/**
 * Exception thrown when SMS request validation fails.
 *
 * Examples:
 * - Invalid phone number format
 * - Missing verification code
 * - Invalid code format
 */
public class SmsValidationException extends SmsException {

    public SmsValidationException(String message) {
        super(message);
    }

    public SmsValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
