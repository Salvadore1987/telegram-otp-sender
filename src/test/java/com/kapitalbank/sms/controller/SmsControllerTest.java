package com.kapitalbank.sms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kapitalbank.sms.exception.SmsApiException;
import com.kapitalbank.sms.model.SmsRequest;
import com.kapitalbank.sms.model.SmsResponse;
import com.kapitalbank.sms.service.SmsMetricsService;
import com.kapitalbank.sms.service.SmsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for SmsController.
 *
 * Uses @WebMvcTest to test only the web layer with mocked services.
 * Demonstrates Spring Boot's slice testing capabilities.
 */
@WebMvcTest(SmsController.class)
@DisplayName("SMS Controller Integration Tests")
class SmsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SmsService smsService;

    @MockBean
    private SmsMetricsService smsMetricsService;

    @Test
    @DisplayName("POST /api/v1/sms/send should return 200 with valid request")
    void shouldSendSmsSuccessfully() throws Exception {
        // Given
        SmsRequest request = SmsRequest.builder()
                .phoneNumber("+1234567890")
                .code("123456")
                .build();

        SmsResponse response = SmsResponse.builder()
                .requestId("test-123")
                .phoneNumber("+1234567890")
                .requestCost(BigDecimal.valueOf(0.01))
                .remainingBalance(BigDecimal.valueOf(10.50))
                .build();

        when(smsService.sendSms(any(SmsRequest.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(post("/api/v1/sms/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.request_id").value("test-123"))
                .andExpect(jsonPath("$.phone_number").value("+1234567890"))
                .andExpect(jsonPath("$.request_cost").value(0.01))
                .andExpect(jsonPath("$.remaining_balance").value(10.50));
    }

    @Test
    @DisplayName("POST /api/v1/sms/send should return 400 with invalid phone number")
    void shouldReturnBadRequestForInvalidPhoneNumber() throws Exception {
        // Given
        SmsRequest request = SmsRequest.builder()
                .phoneNumber("invalid-phone")
                .code("123456")
                .build();

        // When/Then
        mockMvc.perform(post("/api/v1/sms/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"));
    }

    @Test
    @DisplayName("POST /api/v1/sms/send should return 400 with invalid code")
    void shouldReturnBadRequestForInvalidCode() throws Exception {
        // Given
        SmsRequest request = SmsRequest.builder()
                .phoneNumber("+1234567890")
                .code("12") // Too short
                .build();

        // When/Then
        mockMvc.perform(post("/api/v1/sms/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"));
    }

    @Test
    @DisplayName("GET /api/v1/sms/send should work with query parameters")
    void shouldSendSmsWithQueryParameters() throws Exception {
        // Given
        SmsResponse response = SmsResponse.builder()
                .requestId("test-456")
                .phoneNumber("+1234567890")
                .requestCost(BigDecimal.valueOf(0.01))
                .remainingBalance(BigDecimal.valueOf(10.50))
                .build();

        when(smsService.sendVerificationCode("+1234567890", "123456")).thenReturn(response);

        // When/Then
        mockMvc.perform(get("/api/v1/sms/send")
                        .param("phoneNumber", "+1234567890")
                        .param("code", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.request_id").value("test-456"));
    }

    @Test
    @DisplayName("GET /api/v1/sms/status should return status")
    void shouldCheckStatus() throws Exception {
        // Given
        String expectedStatus = "{\"status\":\"ok\"}";
        when(smsService.checkSendAbility()).thenReturn(expectedStatus);

        // When/Then
        mockMvc.perform(get("/api/v1/sms/status"))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedStatus));
    }

    @Test
    @DisplayName("GET /api/v1/sms/metrics should return metrics")
    void shouldGetMetrics() throws Exception {
        // Given
        SmsMetricsService.MetricsSummary metrics = SmsMetricsService.MetricsSummary.builder()
                .totalSent(100L)
                .totalDelivered(95L)
                .totalFailed(5L)
                .totalCost(BigDecimal.valueOf(1.50))
                .currentBalance(BigDecimal.valueOf(50.00))
                .build();

        when(smsService.getMetrics()).thenReturn(metrics);

        // When/Then
        mockMvc.perform(get("/api/v1/sms/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSent").value(100))
                .andExpect(jsonPath("$.totalDelivered").value(95))
                .andExpect(jsonPath("$.totalFailed").value(5));
    }

    @Test
    @DisplayName("Should handle API exceptions with proper error response")
    void shouldHandleApiException() throws Exception {
        // Given
        SmsRequest request = SmsRequest.builder()
                .phoneNumber("+1234567890")
                .code("123456")
                .build();

        when(smsService.sendSms(any(SmsRequest.class)))
                .thenThrow(new SmsApiException("API Error", 400, "Bad Request"));

        // When/Then
        mockMvc.perform(post("/api/v1/sms/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("SMS API error"))
                .andExpect(jsonPath("$.apiStatusCode").value(400));
    }

    @Test
    @DisplayName("GET /api/v1/sms/health should return OK")
    void shouldReturnHealthCheck() throws Exception {
        mockMvc.perform(get("/api/v1/sms/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }
}
