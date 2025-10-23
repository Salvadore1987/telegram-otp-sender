# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Java-based SMS sending service that uses the Telegram Gateway API (https://core.telegram.org/gateway/api) to send SMS verification codes. The application is built with Maven and includes analytics tracking, comprehensive logging, and configurable timeouts.

## Build and Development Commands

**IMPORTANT:** This project requires Java 21. Maven is configured to use Java 21 via `~/.mavenrc`.

### Building
```bash
# Clean and build
mvn clean package

# Build without tests (recommended for fast builds)
mvn clean package -DskipTests

# Install to local Maven repository
mvn clean install

# Alternative: Use the build script
./build.sh clean package
```

### Running
```bash
# Run the application (must set TELEGRAM_API_TOKEN environment variable first)
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar send +1234567890 123456

# Run via Maven exec plugin
mvn exec:java -Dexec.mainClass="com.kapitalbank.sms.TelegramSmsApplication" -Dexec.args="send +1234567890 123456"
```

### Testing
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=TelegramSmsClientTest

# Run specific test method
mvn test -Dtest=TelegramSmsClientTest#testSendSms
```

### Code Quality
```bash
# Compile only
mvn compile

# Compile test sources
mvn test-compile

# Verify build (runs tests and checks)
mvn verify
```

## Architecture

### Layer Structure

1. **Application Layer** (`TelegramSmsApplication.java`)
   - Main entry point with CLI command parsing
   - Handles `send`, `status`, and `analytics` commands
   - Coordinates between service layer and user interface

2. **Service Layer** (`service/SmsService.java`)
   - High-level business logic for sending SMS
   - Integrates client and analytics
   - Provides unified interface for SMS operations

3. **Client Layer** (`client/TelegramSmsClient.java`)
   - Low-level HTTP communication with Telegram Gateway API
   - Uses OkHttp for HTTP requests
   - Handles authentication and request/response serialization
   - Endpoints: `/sendVerificationMessage`, `/checkSendAbility`

4. **Analytics Layer** (`analytics/SmsAnalytics.java`)
   - Thread-safe metrics tracking using atomic counters
   - Records sent/delivered/failed messages
   - Maintains in-memory records with `ConcurrentHashMap`
   - Provides analytics summaries and metrics snapshots

5. **Configuration Layer** (`config/AppConfig.java`)
   - Uses Typesafe Config library
   - Reads from `application.conf`
   - Environment variable overrides via `${?VAR_NAME}`

6. **Model Layer** (`model/`)
   - `SmsRequest` - Request payload for API
   - `SmsResponse` - API response with request ID, cost, balance
   - `SmsStatus` - Enum for message states

### Key Design Patterns

- **Service Pattern**: `SmsService` abstracts business logic from technical details
- **Client Pattern**: `TelegramSmsClient` encapsulates API communication
- **Configuration Pattern**: Externalized config with environment overrides
- **Observer Pattern**: Analytics tracking hooks into send operations
- **Thread Safety**: Analytics uses `AtomicInteger`, `AtomicLong`, and `ConcurrentHashMap`

### Data Flow

```
User Command → TelegramSmsApplication → SmsService → TelegramSmsClient → Telegram API
                                            ↓
                                       SmsAnalytics → Logs
```

## Configuration

### Required Environment Variables
- `TELEGRAM_API_TOKEN` - Your Telegram Gateway API token (REQUIRED)
- `TELEGRAM_CALLBACK_URL` - Optional callback URL for delivery notifications

### Configuration File
`src/main/resources/application.conf` uses HOCON format:
- Supports environment variable substitution with `${?VAR}`
- Nested configuration blocks for organization
- Default values provided for optional settings

### Logging Configuration
`src/main/resources/logback.xml`:
- Console appender for real-time output
- Rolling file appenders for persistence
- Separate logger for analytics (`SMS_ANALYTICS`)
- Daily log rotation with retention policies

## Important Implementation Details

### Phone Number Format
- Must be in E.164 format: `+[country_code][number]`
- Example: `+998901234567` (Uzbekistan), `+1234567890` (US)
- No validation is performed in the code - API will reject invalid formats

### API Authentication
- Uses Bearer token authentication
- Token passed in `Authorization: Bearer <token>` header
- Token sourced from environment variable for security

### Analytics Tracking
- Automatically records all send attempts if enabled
- Uses separate logger (`SMS_ANALYTICS`) to avoid mixing with app logs
- Thread-safe for concurrent operations
- Tracks: total sent, delivered, failed, costs

### Error Handling
- IOException thrown on API failures
- Analytics records failed attempts with reason
- All errors logged with stack traces
- Application exits with code 1 on errors

### Resource Management
- HTTP client connection pooling via OkHttp
- Explicit `close()` methods for cleanup
- Connection and read timeouts configurable

## Testing Strategy

When writing tests:
- Use JUnit 5 (`junit-jupiter`)
- Mock HTTP calls with Mockito
- Test each layer independently
- Mock `OkHttpClient` for client tests
- Mock `TelegramSmsClient` for service tests
- Use `@ExtendWith(MockitoExtension.class)` for Mockito integration

## Dependencies

Key libraries and their purposes:
- **OkHttp** (4.12.0) - HTTP client for API calls
- **Jackson** (2.15.3) - JSON serialization/deserialization
- **SLF4J + Logback** - Logging framework
- **Typesafe Config** - Configuration management
- **JUnit 5 + Mockito** - Testing framework

## Common Development Tasks

### Adding New SMS Operations
1. Add method to `TelegramSmsClient` for API call
2. Add corresponding method to `SmsService` with analytics
3. Add command handler in `TelegramSmsApplication`
4. Update usage in `printUsage()`

### Modifying Analytics
- Update `SmsAnalytics` class for new metrics
- Metrics are exposed via `getMetrics()` and `getAnalyticsSummary()`
- Add logging to `SMS_ANALYTICS` logger if needed

### Adding Configuration Options
1. Add field to `AppConfig.java`
2. Update `application.conf` with new property
3. Use `config.hasPath()` for optional properties
4. Provide sensible defaults

### Changing API Endpoints
- Modify URL construction in `TelegramSmsClient.sendSms()`
- Update request/response models if payload changes
- Adjust Jackson annotations for field mapping

## API Reference

**Telegram SMS Gateway Documentation**: https://core.telegram.org/gateway/api

**Base URL**: `https://gatewayapi.telegram.org`

**Authentication**: Bearer token in Authorization header

**Main Endpoint**: `POST /sendVerificationMessage`
- Request: `{"phone_number": "+123...", "code": "123456", "callback_url": "..."}`
- Response: `{"request_id": "...", "phone_number": "...", "request_cost": 0.01, "remaining_balance": 10.5}`
