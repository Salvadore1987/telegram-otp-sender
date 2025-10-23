package com.kapitalbank.sms.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an SMS send request to Telegram Gateway API.
 *
 * Validation rules:
 * - Phone number must be in E.164 format (e.g., +1234567890)
 * - Code must be 4-6 digits
 * - Callback URL is optional
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsRequest {

    /**
     * Phone number in E.164 format (e.g., +1234567890, +998901234567)
     */
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Phone number must be in E.164 format (e.g., +1234567890)")
    @JsonProperty("phone_number")
    private String phoneNumber;

    /**
     * Verification code (4-6 digits)
     */
    @NotBlank(message = "Verification code is required")
    @Pattern(regexp = "^\\d{4,6}$", message = "Code must be 4-6 digits")
    @JsonProperty("code")
    private String code;

    /**
     * Optional callback URL for delivery notifications
     */
    @JsonProperty("callback_url")
    private String callbackUrl;

    /**
     * Custom toString that masks sensitive verification code
     */
    @Override
    public String toString() {
        return "SmsRequest{" +
                "phoneNumber='" + phoneNumber + '\'' +
                ", code='***'" + // Mask code for security
                ", callbackUrl='" + callbackUrl + '\'' +
                '}';
    }
}
