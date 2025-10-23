package com.kapitalbank.sms.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Configuration properties for Telegram SMS Gateway.
 *
 * Binds to properties prefixed with "telegram" in application.yml.
 * All properties are validated using JSR-303 Bean Validation.
 */
@Data
@Validated
@ConfigurationProperties(prefix = "telegram")
public class TelegramProperties {

    /**
     * API configuration for Telegram Gateway
     */
    private Api api = new Api();

    /**
     * Optional callback URL for delivery notifications
     */
    private String callbackUrl;

    /**
     * HTTP client configuration
     */
    private HttpClient httpClient = new HttpClient();

    @Data
    public static class Api {
        /**
         * Base URL for Telegram Gateway API
         */
        @NotBlank(message = "Telegram API URL must not be blank")
        private String url = "https://gatewayapi.telegram.org";

        /**
         * API authentication token (required)
         */
        @NotBlank(message = "Telegram API token must be provided via TELEGRAM_API_TOKEN environment variable")
        private String token;
    }

    @Data
    public static class HttpClient {
        /**
         * Connection timeout duration
         */
        private Duration connectTimeout = Duration.ofSeconds(10);

        /**
         * Read timeout duration
         */
        private Duration readTimeout = Duration.ofSeconds(30);

        /**
         * Write timeout duration
         */
        private Duration writeTimeout = Duration.ofSeconds(30);
    }
}