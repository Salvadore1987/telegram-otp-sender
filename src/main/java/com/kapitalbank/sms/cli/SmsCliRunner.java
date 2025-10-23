package com.kapitalbank.sms.cli;

import com.kapitalbank.sms.model.SmsResponse;
import com.kapitalbank.sms.service.SmsMetricsService;
import com.kapitalbank.sms.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnNotWebApplication;
import org.springframework.stereotype.Component;

/**
 * Command-line interface runner for SMS operations.
 *
 * Executes when the application runs in CLI mode (not as a web server).
 * Parses command-line arguments and executes the appropriate SMS operation.
 *
 * Commands:
 * - send <phone> <code>  : Send an SMS verification code
 * - status               : Check send ability (account balance and status)
 * - metrics              : Display current metrics summary
 */
@Slf4j
@Component
@ConditionalOnNotWebApplication
@RequiredArgsConstructor
public class SmsCliRunner implements CommandLineRunner {

    private final SmsService smsService;

    @Override
    public void run(String... args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0].toLowerCase();

        try {
            switch (command) {
                case "send" -> handleSendCommand(args);
                case "status" -> handleStatusCommand();
                case "metrics" -> handleMetricsCommand();
                case "help" -> printUsage();
                default -> {
                    System.err.println("Unknown command: " + command);
                    printUsage();
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            log.error("Command execution failed: {}", e.getMessage(), e);
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Handles the 'send' command to send an SMS.
     */
    private void handleSendCommand(String[] args) {
        if (args.length < 3) {
            System.err.println("Error: 'send' command requires phone number and code");
            System.err.println("Usage: send <phone_number> <code>");
            System.err.println("Example: send +1234567890 123456");
            System.exit(1);
        }

        String phoneNumber = args[1];
        String code = args[2];

        // Validate inputs
        if (!smsService.isValidPhoneNumber(phoneNumber)) {
            System.err.println("Error: Invalid phone number format");
            System.err.println("Phone number must be in E.164 format (e.g., +1234567890)");
            System.exit(1);
        }

        if (!smsService.isValidCode(code)) {
            System.err.println("Error: Invalid verification code format");
            System.err.println("Code must be 4-6 digits");
            System.exit(1);
        }

        System.out.println("Sending SMS to " + phoneNumber + "...");

        SmsResponse response = smsService.sendVerificationCode(phoneNumber, code);

        // Print success message
        System.out.println("\n✓ SMS Sent Successfully!");
        System.out.println("─────────────────────────────────────");
        System.out.println("Request ID:        " + response.getRequestId());
        System.out.println("Phone Number:      " + response.getPhoneNumber());
        System.out.println("Cost:              $" + response.getRequestCost());
        System.out.println("Remaining Balance: $" + response.getRemainingBalance());
        System.out.println("─────────────────────────────────────");
    }

    /**
     * Handles the 'status' command to check send ability.
     */
    private void handleStatusCommand() {
        System.out.println("Checking send ability...");

        String status = smsService.checkSendAbility();

        System.out.println("\nSend Ability Status:");
        System.out.println("─────────────────────────────────────");
        System.out.println(status);
        System.out.println("─────────────────────────────────────");
    }

    /**
     * Handles the 'metrics' command to display analytics.
     */
    private void handleMetricsCommand() {
        String summary = smsService.getMetricsSummary();

        System.out.println("\n" + summary);
        System.out.println("─────────────────────────────────────");
    }

    /**
     * Prints usage information.
     */
    private void printUsage() {
        System.out.println("\nTelegram SMS Sender - Command Line Interface");
        System.out.println("═════════════════════════════════════════════");
        System.out.println();
        System.out.println("USAGE:");
        System.out.println("  java -jar telegram-sms-sender.jar <command> [arguments]");
        System.out.println();
        System.out.println("COMMANDS:");
        System.out.println("  send <phone> <code>   Send an SMS verification code");
        System.out.println("                        - phone: E.164 format (e.g., +1234567890)");
        System.out.println("                        - code: 4-6 digit verification code");
        System.out.println();
        System.out.println("  status                Check send ability (account balance & status)");
        System.out.println();
        System.out.println("  metrics               Display current metrics and analytics");
        System.out.println();
        System.out.println("  help                  Show this help message");
        System.out.println();
        System.out.println("EXAMPLES:");
        System.out.println("  java -jar telegram-sms-sender.jar send +1234567890 123456");
        System.out.println("  java -jar telegram-sms-sender.jar status");
        System.out.println("  java -jar telegram-sms-sender.jar metrics");
        System.out.println();
        System.out.println("ENVIRONMENT VARIABLES:");
        System.out.println("  TELEGRAM_API_TOKEN     (Required) Your Telegram Gateway API token");
        System.out.println("  TELEGRAM_API_URL       (Optional) API base URL");
        System.out.println("  TELEGRAM_CALLBACK_URL  (Optional) Callback URL for delivery notifications");
        System.out.println("  SMS_ANALYTICS_ENABLED  (Optional) Enable/disable analytics (default: true)");
        System.out.println();
        System.out.println("For REST API mode, run without arguments:");
        System.out.println("  java -jar telegram-sms-sender.jar");
        System.out.println();
    }
}
