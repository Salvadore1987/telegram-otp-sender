package com.kapitalbank.sms.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Represents the delivery status of an SMS message.
 *
 * Status flow:
 * PENDING → SENT → DELIVERED (success path)
 * PENDING → SENT → FAILED (failure path)
 * PENDING → FAILED (immediate failure)
 */
@Getter
@RequiredArgsConstructor
public enum SmsStatus {

    /**
     * SMS is queued but not yet sent
     */
    PENDING("Pending", "SMS is queued for sending"),

    /**
     * SMS has been sent to the carrier
     */
    SENT("Sent", "SMS has been sent to the carrier"),

    /**
     * SMS was successfully delivered to the recipient
     */
    DELIVERED("Delivered", "SMS was delivered successfully"),

    /**
     * SMS delivery failed
     */
    FAILED("Failed", "SMS delivery failed");

    /**
     * Human-readable display name
     */
    private final String displayName;

    /**
     * Detailed description of this status
     */
    private final String description;

    /**
     * Check if this status represents a terminal state (completed or failed)
     */
    public boolean isTerminal() {
        return this == DELIVERED || this == FAILED;
    }

    /**
     * Check if this status represents a successful delivery
     */
    public boolean isSuccess() {
        return this == DELIVERED;
    }
}
