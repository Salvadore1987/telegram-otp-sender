package com.kapitalbank.sms.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Represents the response from Telegram SMS Gateway API.
 *
 * Contains information about the sent SMS including request ID,
 * cost, and remaining account balance.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsResponse {

    /**
     * Unique identifier for this SMS request
     */
    @JsonProperty("request_id")
    private String requestId;

    /**
     * Phone number the SMS was sent to
     */
    @JsonProperty("phone_number")
    private String phoneNumber;

    /**
     * Cost of sending this SMS in USD
     * Using BigDecimal for accurate financial calculations
     */
    @JsonProperty("request_cost")
    private BigDecimal requestCost;

    /**
     * Remaining account balance in USD after this request
     * Using BigDecimal for accurate financial calculations
     */
    @JsonProperty("remaining_balance")
    private BigDecimal remainingBalance;
}
