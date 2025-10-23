package com.kapitalbank.sms.service;

import com.kapitalbank.sms.client.TelegramSmsClient;
import com.kapitalbank.sms.config.SmsAnalyticsProperties;
import com.kapitalbank.sms.exception.SmsApiException;
import com.kapitalbank.sms.model.SmsRequest;
import com.kapitalbank.sms.model.SmsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SmsService.
 *
 * Demonstrates Spring Boot testing best practices:
 * - Mocking dependencies with Mockito
 * - Testing success and failure scenarios
 * - Verifying interactions
 * - Using AssertJ for fluent assertions
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SMS Service Tests")
class SmsServiceTest {

    @Mock
    private TelegramSmsClient telegramSmsClient;

    @Mock
    private SmsMetricsService metricsService;

    @Mock
    private SmsAnalyticsProperties analyticsProperties;

    @InjectMocks
    private SmsService smsService;

    private SmsResponse mockResponse;

    @BeforeEach
    void setUp() {
        mockResponse = SmsResponse.builder()
                .requestId("test-request-123")
                .phoneNumber("+1234567890")
                .requestCost(BigDecimal.valueOf(0.01))
                .remainingBalance(BigDecimal.valueOf(10.50))
                .build();
    }

    @Test
    @DisplayName("Should send SMS successfully")
    void shouldSendSmsSuccessfully() {
        // Given
        String phoneNumber = "+1234567890";
        String code = "123456";

        when(analyticsProperties.isEnabled()).thenReturn(false);
        when(telegramSmsClient.sendSms(any(SmsRequest.class))).thenReturn(mockResponse);

        // When
        SmsResponse response = smsService.sendVerificationCode(phoneNumber, code);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getRequestId()).isEqualTo("test-request-123");
        assertThat(response.getPhoneNumber()).isEqualTo(phoneNumber);
        assertThat(response.getRequestCost()).isEqualByComparingTo(BigDecimal.valueOf(0.01));
        assertThat(response.getRemainingBalance()).isEqualByComparingTo(BigDecimal.valueOf(10.50));

        verify(telegramSmsClient, times(1)).sendSms(any(SmsRequest.class));
        verify(metricsService, never()).recordSmsSent(any());
    }

    @Test
    @DisplayName("Should record metrics when analytics enabled")
    void shouldRecordMetricsWhenAnalyticsEnabled() {
        // Given
        String phoneNumber = "+1234567890";
        String code = "123456";

        io.micrometer.core.instrument.Timer mockTimer = mock(io.micrometer.core.instrument.Timer.class);
        when(mockTimer.record(any(java.util.function.Supplier.class))).thenAnswer(invocation -> {
            java.util.function.Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        when(analyticsProperties.isEnabled()).thenReturn(true);
        when(metricsService.getSendTimer()).thenReturn(mockTimer);
        when(telegramSmsClient.sendSms(any(SmsRequest.class))).thenReturn(mockResponse);

        // When
        smsService.sendVerificationCode(phoneNumber, code);

        // Then
        verify(metricsService).recordSmsSent(mockResponse);
    }

    @Test
    @DisplayName("Should handle API exception and record failure")
    void shouldHandleApiExceptionAndRecordFailure() {
        // Given
        String phoneNumber = "+1234567890";
        String code = "123456";

        io.micrometer.core.instrument.Timer mockTimer = mock(io.micrometer.core.instrument.Timer.class);
        when(mockTimer.record(any(java.util.function.Supplier.class))).thenAnswer(invocation -> {
            java.util.function.Supplier<?> supplier = invocation.getArgument(0);
            try {
                return supplier.get();
            } catch (Exception e) {
                throw e;
            }
        });

        when(analyticsProperties.isEnabled()).thenReturn(true);
        when(metricsService.getSendTimer()).thenReturn(mockTimer);
        when(telegramSmsClient.sendSms(any(SmsRequest.class)))
                .thenThrow(new SmsApiException("API Error", 400, "Bad Request"));

        // When/Then
        assertThatThrownBy(() -> smsService.sendVerificationCode(phoneNumber, code))
                .isInstanceOf(SmsApiException.class)
                .hasMessageContaining("API Error");

        verify(metricsService).recordSmsFailed("API Error");
    }

    @Test
    @DisplayName("Should validate phone number format")
    void shouldValidatePhoneNumberFormat() {
        // Valid phone numbers
        assertThat(smsService.isValidPhoneNumber("+1234567890")).isTrue();
        assertThat(smsService.isValidPhoneNumber("+998901234567")).isTrue();

        // Invalid phone numbers
        assertThat(smsService.isValidPhoneNumber("1234567890")).isFalse();
        assertThat(smsService.isValidPhoneNumber("+0234567890")).isFalse(); // Can't start with 0
        assertThat(smsService.isValidPhoneNumber("")).isFalse();
        assertThat(smsService.isValidPhoneNumber(null)).isFalse();
    }

    @Test
    @DisplayName("Should validate verification code format")
    void shouldValidateVerificationCodeFormat() {
        // Valid codes
        assertThat(smsService.isValidCode("1234")).isTrue();
        assertThat(smsService.isValidCode("123456")).isTrue();

        // Invalid codes
        assertThat(smsService.isValidCode("123")).isFalse(); // Too short
        assertThat(smsService.isValidCode("1234567")).isFalse(); // Too long
        assertThat(smsService.isValidCode("abcd")).isFalse(); // Not digits
        assertThat(smsService.isValidCode("")).isFalse();
        assertThat(smsService.isValidCode(null)).isFalse();
    }

    @Test
    @DisplayName("Should check send ability")
    void shouldCheckSendAbility() {
        // Given
        String expectedStatus = "{\"status\":\"ok\",\"balance\":10.50}";
        when(telegramSmsClient.checkSendAbility()).thenReturn(expectedStatus);

        // When
        String status = smsService.checkSendAbility();

        // Then
        assertThat(status).isEqualTo(expectedStatus);
        verify(telegramSmsClient, times(1)).checkSendAbility();
    }

    @Test
    @DisplayName("Should record delivery when analytics enabled")
    void shouldRecordDeliveryWhenAnalyticsEnabled() {
        // Given
        String requestId = "test-request-123";
        when(analyticsProperties.isEnabled()).thenReturn(true);

        // When
        smsService.recordDelivery(requestId);

        // Then
        verify(metricsService).recordSmsDelivered();
    }

    @Test
    @DisplayName("Should not record delivery when analytics disabled")
    void shouldNotRecordDeliveryWhenAnalyticsDisabled() {
        // Given
        String requestId = "test-request-123";
        when(analyticsProperties.isEnabled()).thenReturn(false);

        // When
        smsService.recordDelivery(requestId);

        // Then
        verify(metricsService, never()).recordSmsDelivered();
    }
}
