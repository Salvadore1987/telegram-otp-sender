package com.kapitalbank.sms.exception;

import lombok.Getter;

/**
 * Exception thrown when the Telegram Gateway API returns an error response.
 *
 * Includes the HTTP status code and response body for detailed error handling.
 */
@Getter
public class SmsApiException extends SmsException {

    private final int statusCode;
    private final String responseBody;

    public SmsApiException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public SmsApiException(String message, int statusCode, String responseBody, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    @Override
    public String toString() {
        return String.format("SmsApiException{statusCode=%d, message='%s', responseBody='%s'}",
                statusCode, getMessage(), responseBody);
    }
}
