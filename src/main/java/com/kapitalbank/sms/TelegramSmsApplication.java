package com.kapitalbank.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Main Spring Boot application for Telegram SMS Sender.
 *
 * This application provides two modes of operation:
 * 1. CLI Mode: Run with command-line arguments to send SMS
 * 2. REST API Mode: Run as a web server with REST endpoints
 *
 * Features:
 * - Spring Boot 3 with dependency injection
 * - Reactive WebClient for HTTP requests
 * - Micrometer metrics with Actuator endpoints
 * - Comprehensive validation and error handling
 * - Production-ready monitoring capabilities
 *
 * Usage:
 *   CLI Mode:
 *     java -jar telegram-sms-sender.jar send +1234567890 123456
 *     java -jar telegram-sms-sender.jar status
 *     java -jar telegram-sms-sender.jar metrics
 *
 *   REST API Mode (no arguments):
 *     java -jar telegram-sms-sender.jar
 *     Server will start on http://localhost:8080
 *
 * Environment Variables:
 *   TELEGRAM_API_TOKEN  - Required: Your Telegram Gateway API token
 *   TELEGRAM_API_URL    - Optional: API base URL (default: https://gatewayapi.telegram.org)
 *   TELEGRAM_CALLBACK_URL - Optional: Callback URL for delivery notifications
 */
@Slf4j
@SpringBootApplication
@ConfigurationPropertiesScan
public class TelegramSmsApplication {

    public static void main(String[] args) {
        log.info("Starting Telegram SMS Sender Application");

        // Check if running in CLI mode (has command-line arguments)
        if (args.length > 0 && !isSpringBootArgument(args[0])) {
            // CLI mode - disable web server
            System.setProperty("spring.main.web-application-type", "none");
            log.info("Running in CLI mode with command: {}", args[0]);
        } else {
            // REST API mode - enable web server
            log.info("Running in REST API mode. Server will start on configured port (default: 8080)");
        }

        SpringApplication.run(TelegramSmsApplication.class, args);
    }

    /**
     * Checks if an argument is a Spring Boot argument (starts with --).
     */
    private static boolean isSpringBootArgument(String arg) {
        return arg.startsWith("--") || arg.startsWith("-D");
    }
}
