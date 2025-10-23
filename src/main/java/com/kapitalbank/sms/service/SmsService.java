package com.kapitalbank.sms.service;

import com.kapitalbank.sms.client.TelegramSmsClient;
import com.kapitalbank.sms.config.SmsAnalyticsProperties;
import com.kapitalbank.sms.exception.SmsValidationException;
import com.kapitalbank.sms.model.SmsRequest;
import com.kapitalbank.sms.model.SmsResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * High-level service for sending SMS messages with validation and metrics tracking.
 *
 * Features:
 * - Request validation using JSR-303 Bean Validation
 * - Automatic metrics tracking via Micrometer
 * - Comprehensive error handling
 * - Logging of all operations
 *
 * This service uses dependency injection for all dependencies,
 * making it easily testable and maintainable.
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class SmsService {

    private final TelegramSmsClient telegramSmsClient;
    private final SmsMetricsService metricsService;
    private final SmsAnalyticsProperties analyticsProperties;

    /**
     * Sends a verification code via SMS.
     *
     * @param phoneNumber Phone number in E.164 format (e.g., +1234567890)
     * @param code Verification code to send (4-6 digits)
     * @return SmsResponse containing request details
     * @throws SmsValidationException if validation fails
     */
    public SmsResponse sendVerificationCode(String phoneNumber, String code) {
        log.info("Attempting to send SMS to: {}", phoneNumber);

        // Build and validate request
        SmsRequest request = SmsRequest.builder()
                .phoneNumber(phoneNumber)
                .code(code)
                .build();

        return sendSms(request);
    }

    /**
     * Sends an SMS using a fully constructed and validated request.
     *
     * @param request The SMS request with validation annotations
     * @return SmsResponse containing request details
     */
    public SmsResponse sendSms(@Valid SmsRequest request) {
        log.info("Sending SMS to: {}", request.getPhoneNumber());

        try {
            // Send SMS and track timing if analytics enabled
            SmsResponse response;
            if (analyticsProperties.isEnabled()) {
                response = metricsService.getSendTimer().record(() ->
                        telegramSmsClient.sendSms(request)
                );
            } else {
                response = telegramSmsClient.sendSms(request);
            }

            // Record success metrics
            if (analyticsProperties.isEnabled()) {
                metricsService.recordSmsSent(response);
            }

            log.info("Successfully sent SMS to {}. Request ID: {}, Cost: ${}, Balance: ${}",
                    request.getPhoneNumber(),
                    response.getRequestId(),
                    response.getRequestCost(),
                    response.getRemainingBalance());

            return response;

        } catch (Exception e) {
            // Record failure metrics
            if (analyticsProperties.isEnabled()) {
                metricsService.recordSmsFailed(e.getMessage());
            }

            log.error("Failed to send SMS to {}: {}",
                    request.getPhoneNumber(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Checks the ability to send SMS (account balance and status).
     *
     * Note: This does NOT check individual message status.
     * For delivery status tracking, use callback URLs.
     *
     * @return Status information as JSON string
     */
    public String checkSendAbility() {
        log.info("Checking send ability");
        return telegramSmsClient.checkSendAbility();
    }

    /**
     * Records that an SMS was delivered (typically called from a webhook/callback).
     *
     * @param requestId The request ID of the delivered SMS
     */
    public void recordDelivery(String requestId) {
        if (analyticsProperties.isEnabled()) {
            metricsService.recordSmsDelivered();
            log.info("Recorded delivery for request ID: {}", requestId);
        }
    }

    /**
     * Gets analytics summary with current metrics.
     *
     * @return Formatted metrics summary
     */
    public String getMetricsSummary() {
        if (!analyticsProperties.isEnabled()) {
            return "Analytics are disabled. Enable them by setting sms.analytics.enabled=true";
        }

        SmsMetricsService.MetricsSummary summary = metricsService.getMetricsSummary();
        return summary.toString();
    }

    /**
     * Gets current metrics as a structured object.
     *
     * @return Metrics summary object
     */
    public SmsMetricsService.MetricsSummary getMetrics() {
        return metricsService.getMetricsSummary();
    }

    /**
     * Validates a phone number format (E.164).
     *
     * @param phoneNumber The phone number to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return false;
        }
        // E.164 format: + followed by 1-15 digits
        return phoneNumber.matches("^\\+[1-9]\\d{1,14}$");
    }

    /**
     * Validates a verification code format (4-6 digits).
     *
     * @param code The code to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidCode(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        // 4-6 digits
        return code.matches("^\\d{4,6}$");
    }
}
