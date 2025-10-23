package com.kapitalbank.sms.config;

import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for SMS Analytics.
 *
 * Binds to properties prefixed with "sms.analytics" in application.yml.
 */
@Data
@Validated
@ConfigurationProperties(prefix = "sms.analytics")
public class SmsAnalyticsProperties {

    /**
     * Enable or disable analytics tracking
     */
    private boolean enabled = true;

    /**
     * Maximum number of SMS records to keep in memory
     */
    @Min(value = 100, message = "Max records must be at least 100")
    private int maxRecords = 10000;
}
