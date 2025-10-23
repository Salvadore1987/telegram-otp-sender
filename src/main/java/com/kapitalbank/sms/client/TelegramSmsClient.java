package com.kapitalbank.sms.client;

import com.kapitalbank.sms.config.TelegramProperties;
import com.kapitalbank.sms.exception.SmsApiException;
import com.kapitalbank.sms.exception.SmsNetworkException;
import com.kapitalbank.sms.model.SmsRequest;
import com.kapitalbank.sms.model.SmsResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

/**
 * Client for interacting with Telegram SMS Gateway API using Spring WebClient.
 *
 * Features:
 * - Reactive HTTP client with connection pooling
 * - Automatic retry on network failures
 * - Comprehensive error handling with custom exceptions
 * - Request/response validation
 *
 * Documentation: https://core.telegram.org/gateway/api
 */
@Slf4j
@Component
@Validated
@RequiredArgsConstructor
public class TelegramSmsClient {

    private final WebClient webClient;
    private final TelegramProperties telegramProperties;

    private static final String SEND_VERIFICATION_ENDPOINT = "/sendVerificationMessage";
    private static final String CHECK_SEND_ABILITY_ENDPOINT = "/checkSendAbility";

    /**
     * Sends an SMS verification code using Telegram SMS Gateway.
     *
     * @param phoneNumber The phone number to send SMS to (E.164 format)
     * @param code The verification code to send (4-6 digits)
     * @return SmsResponse containing request details
     * @throws SmsApiException if the API returns an error response
     * @throws SmsNetworkException if a network error occurs
     */
    public SmsResponse sendSms(String phoneNumber, String code) {
        return sendSms(phoneNumber, code, telegramProperties.getCallbackUrl());
    }

    /**
     * Sends an SMS verification code with a custom callback URL.
     *
     * @param phoneNumber The phone number to send SMS to (E.164 format)
     * @param code The verification code to send (4-6 digits)
     * @param callbackUrl Optional callback URL for delivery updates
     * @return SmsResponse containing request details
     * @throws SmsApiException if the API returns an error response
     * @throws SmsNetworkException if a network error occurs
     */
    public SmsResponse sendSms(String phoneNumber, String code, String callbackUrl) {
        SmsRequest request = SmsRequest.builder()
                .phoneNumber(phoneNumber)
                .code(code)
                .callbackUrl(callbackUrl)
                .build();

        return sendSms(request);
    }

    /**
     * Sends an SMS using a fully constructed SmsRequest object.
     *
     * @param request The SMS request with validation
     * @return SmsResponse containing request details
     * @throws SmsApiException if the API returns an error response
     * @throws SmsNetworkException if a network error occurs
     */
    public SmsResponse sendSms(@Valid SmsRequest request) {
        log.debug("Sending SMS request to {} for phone: {}",
                telegramProperties.getApi().getUrl(), request.getPhoneNumber());

        try {
            SmsResponse response = webClient.post()
                    .uri(SEND_VERIFICATION_ENDPOINT)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(SmsResponse.class)
                    .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                            .filter(this::isRetryableException)
                            .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) ->
                                    new SmsNetworkException("Failed after " + retrySignal.totalRetries() + " retries",
                                            retrySignal.failure())))
                    .onErrorMap(WebClientResponseException.class, this::mapToSmsApiException)
                    .onErrorMap(throwable -> !(throwable instanceof SmsApiException || throwable instanceof SmsNetworkException),
                            throwable -> new SmsNetworkException("Network error occurred while sending SMS", throwable))
                    .block();

            if (response == null) {
                throw new SmsApiException("Received null response from API", 0, "");
            }

            log.info("SMS sent successfully. Request ID: {}, Phone: {}, Cost: {}, Remaining Balance: {}",
                    response.getRequestId(),
                    response.getPhoneNumber(),
                    response.getRequestCost(),
                    response.getRemainingBalance());

            return response;
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", request.getPhoneNumber(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Checks the ability to send SMS (account balance and status).
     *
     * Note: This endpoint checks sending ability, not individual message status.
     * For message status tracking, use callback URLs.
     *
     * @return Status information as JSON string
     * @throws SmsApiException if the API returns an error response
     * @throws SmsNetworkException if a network error occurs
     */
    public String checkSendAbility() {
        log.debug("Checking send ability at {}", telegramProperties.getApi().getUrl());

        try {
            String response = webClient.get()
                    .uri(CHECK_SEND_ABILITY_ENDPOINT)
                    .retrieve()
                    .bodyToMono(String.class)
                    .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                            .filter(this::isRetryableException))
                    .onErrorMap(WebClientResponseException.class, this::mapToSmsApiException)
                    .onErrorMap(throwable -> !(throwable instanceof SmsApiException),
                            throwable -> new SmsNetworkException("Network error occurred while checking send ability", throwable))
                    .block();

            log.debug("Send ability check successful: {}", response);
            return response;
        } catch (Exception e) {
            log.error("Failed to check send ability: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Reactive version of sendSms for async/reactive applications.
     *
     * @param request The SMS request
     * @return Mono of SmsResponse
     */
    public Mono<SmsResponse> sendSmsAsync(@Valid SmsRequest request) {
        log.debug("Sending SMS request (async) to {} for phone: {}",
                telegramProperties.getApi().getUrl(), request.getPhoneNumber());

        return webClient.post()
                .uri(SEND_VERIFICATION_ENDPOINT)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(SmsResponse.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .filter(this::isRetryableException))
                .onErrorMap(WebClientResponseException.class, this::mapToSmsApiException)
                .onErrorMap(throwable -> !(throwable instanceof SmsApiException || throwable instanceof SmsNetworkException),
                        throwable -> new SmsNetworkException("Network error occurred while sending SMS", throwable))
                .doOnSuccess(response -> log.info("SMS sent successfully (async). Request ID: {}, Phone: {}",
                        response.getRequestId(), response.getPhoneNumber()))
                .doOnError(error -> log.error("Failed to send SMS (async): {}", error.getMessage()));
    }

    /**
     * Determines if an exception is retryable (network errors, timeouts, 5xx errors).
     */
    private boolean isRetryableException(Throwable throwable) {
        if (throwable instanceof WebClientResponseException responseException) {
            int statusCode = responseException.getStatusCode().value();
            // Retry on server errors (5xx) but not client errors (4xx)
            return statusCode >= 500 && statusCode < 600;
        }
        // Retry on network errors (timeouts, connection refused, etc.)
        return !(throwable instanceof SmsApiException);
    }

    /**
     * Maps WebClientResponseException to SmsApiException with detailed information.
     */
    private SmsApiException mapToSmsApiException(WebClientResponseException ex) {
        String responseBody = ex.getResponseBodyAsString();
        int statusCode = ex.getStatusCode().value();

        return new SmsApiException(
                String.format("SMS API request failed with status %d: %s", statusCode, ex.getStatusText()),
                statusCode,
                responseBody,
                ex
        );
    }
}
