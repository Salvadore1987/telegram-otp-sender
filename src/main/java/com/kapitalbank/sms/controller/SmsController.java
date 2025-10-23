package com.kapitalbank.sms.controller;

import com.kapitalbank.sms.model.SmsRequest;
import com.kapitalbank.sms.model.SmsResponse;
import com.kapitalbank.sms.service.SmsMetricsService;
import com.kapitalbank.sms.service.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * REST API controller for SMS operations.
 *
 * Provides endpoints for:
 * - Sending SMS verification codes
 * - Checking send ability
 * - Viewing metrics
 * - Recording delivery callbacks
 *
 * All endpoints use standard HTTP methods and return appropriate status codes.
 * Validation is performed automatically using Bean Validation annotations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/sms")
@ConditionalOnWebApplication
@Validated
@RequiredArgsConstructor
@Tag(name = "SMS", description = "SMS sending and management API")
public class SmsController {

    private final SmsService smsService;

    /**
     * Sends an SMS verification code (synchronous).
     *
     * @param request The SMS request with phone number and code
     * @return The SMS response with request ID and cost information
     */
    @PostMapping("/send")
    @Operation(summary = "Send SMS verification code", description = "Sends an SMS verification code to the specified phone number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "SMS sent successfully",
                    content = @Content(schema = @Schema(implementation = SmsResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request (validation failed)",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Server error or API failure",
                    content = @Content)
    })
    public ResponseEntity<SmsResponse> sendSms(
            @Valid @RequestBody @Parameter(description = "SMS request details") SmsRequest request) {

        log.info("REST API: Received SMS send request for phone: {}", request.getPhoneNumber());

        SmsResponse response = smsService.sendSms(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Sends an SMS verification code using simple query parameters (alternative endpoint).
     *
     * @param phoneNumber Phone number in E.164 format
     * @param code Verification code (4-6 digits)
     * @return The SMS response with request ID and cost information
     */
    @GetMapping("/send")
    @Operation(summary = "Send SMS (simple)", description = "Send SMS using query parameters (simpler alternative)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "SMS sent successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<SmsResponse> sendSmsSimple(
            @RequestParam
            @NotBlank(message = "Phone number is required")
            @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Phone number must be in E.164 format")
            @Parameter(description = "Phone number in E.164 format (e.g., +1234567890)")
            String phoneNumber,

            @RequestParam
            @NotBlank(message = "Code is required")
            @Pattern(regexp = "^\\d{4,6}$", message = "Code must be 4-6 digits")
            @Parameter(description = "Verification code (4-6 digits)")
            String code) {

        log.info("REST API: Received simple SMS send request for phone: {}", phoneNumber);

        SmsResponse response = smsService.sendVerificationCode(phoneNumber, code);

        return ResponseEntity.ok(response);
    }

    /**
     * Checks the ability to send SMS (account balance and status).
     *
     * @return Status information as JSON string
     */
    @GetMapping("/status")
    @Operation(summary = "Check send ability", description = "Check account status and balance")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<String> checkStatus() {
        log.info("REST API: Checking send ability");

        String status = smsService.checkSendAbility();

        return ResponseEntity.ok(status);
    }

    /**
     * Gets current metrics summary.
     *
     * @return Metrics summary with counts, costs, and rates
     */
    @GetMapping("/metrics")
    @Operation(summary = "Get metrics", description = "Retrieve current SMS metrics and analytics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Metrics retrieved successfully"),
            @ApiResponse(responseCode = "503", description = "Analytics disabled")
    })
    public ResponseEntity<SmsMetricsService.MetricsSummary> getMetrics() {
        log.info("REST API: Getting metrics summary");

        SmsMetricsService.MetricsSummary metrics = smsService.getMetrics();

        return ResponseEntity.ok(metrics);
    }

    /**
     * Records an SMS delivery (webhook endpoint for Telegram callbacks).
     *
     * @param requestId The request ID of the delivered SMS
     * @return Success response
     */
    @PostMapping("/delivery/{requestId}")
    @Operation(summary = "Record delivery", description = "Webhook endpoint for recording SMS delivery")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Delivery recorded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request ID")
    })
    public ResponseEntity<String> recordDelivery(
            @PathVariable
            @NotBlank(message = "Request ID is required")
            @Parameter(description = "The request ID of the delivered SMS")
            String requestId) {

        log.info("REST API: Recording delivery for request ID: {}", requestId);

        smsService.recordDelivery(requestId);

        return ResponseEntity.ok("Delivery recorded successfully");
    }

    /**
     * Health check endpoint (simple).
     *
     * @return OK response
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Simple health check endpoint")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
