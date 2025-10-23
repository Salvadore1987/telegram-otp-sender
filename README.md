# Telegram SMS Sender - Spring Boot 3

A modern, production-ready SMS sending service built with **Spring Boot 3** that integrates with the [Telegram Gateway API](https://core.telegram.org/gateway/api) to send SMS verification codes.

## Features

✅ **Spring Boot 3** - Modern framework with dependency injection and auto-configuration
✅ **Reactive WebClient** - Non-blocking HTTP client with automatic retries
✅ **REST API** - Full-featured REST endpoints with OpenAPI documentation
✅ **CLI Mode** - Command-line interface for quick SMS sending
✅ **Micrometer Metrics** - Production-ready metrics with Actuator endpoints
✅ **Comprehensive Validation** - JSR-303 Bean Validation on all inputs
✅ **Global Exception Handling** - Consistent error responses across all endpoints
✅ **Lombok** - Reduced boilerplate code
✅ **Unit & Integration Tests** - Full test coverage with JUnit 5 and MockMvc
✅ **Type-Safe Configuration** - `@ConfigurationProperties` with validation

## Architecture

### Technology Stack

- **Java 17** - Modern Java with records and pattern matching
- **Spring Boot 3.2.5** - Latest stable Spring Boot
- **Spring WebFlux** - Reactive web framework with WebClient
- **Micrometer** - Metrics and observability
- **Lombok** - Reduces boilerplate code
- **JUnit 5** - Modern testing framework
- **AssertJ** - Fluent assertion library

### Project Structure

```
src/
├── main/
│   ├── java/com/kapitalbank/sms/
│   │   ├── TelegramSmsApplication.java        # Main Spring Boot application
│   │   ├── cli/
│   │   │   └── SmsCliRunner.java              # CLI command runner
│   │   ├── client/
│   │   │   └── TelegramSmsClient.java         # WebClient-based HTTP client
│   │   ├── config/
│   │   │   ├── ApplicationConfig.java         # Spring configuration
│   │   │   ├── TelegramProperties.java        # Telegram config properties
│   │   │   └── SmsAnalyticsProperties.java    # Analytics config properties
│   │   ├── controller/
│   │   │   ├── SmsController.java             # REST API endpoints
│   │   │   └── GlobalExceptionHandler.java    # Global error handling
│   │   ├── exception/
│   │   │   ├── SmsException.java              # Base exception
│   │   │   ├── SmsApiException.java           # API errors
│   │   │   ├── SmsNetworkException.java       # Network errors
│   │   │   └── SmsValidationException.java    # Validation errors
│   │   ├── model/
│   │   │   ├── SmsRequest.java                # Request DTO
│   │   │   ├── SmsResponse.java               # Response DTO
│   │   │   └── SmsStatus.java                 # Status enum
│   │   └── service/
│   │       ├── SmsService.java                # Business logic
│   │       └── SmsMetricsService.java         # Micrometer metrics
│   └── resources/
│       ├── application.yml                    # Configuration
│       └── logback-spring.xml                 # Logging configuration
└── test/
    └── java/com/kapitalbank/sms/
        ├── controller/
        │   └── SmsControllerTest.java         # REST API tests
        └── service/
            └── SmsServiceTest.java            # Service layer tests
```

## Quick Start

### Prerequisites

- Java 17 or later
- Maven 3.6+
- Telegram Gateway API token ([Get one here](https://core.telegram.org/gateway))

### Installation

1. Clone the repository:
```bash
git clone https://github.com/your-org/telegram-sms-sender.git
cd telegram-sms-sender
```

2. Set your API token as an environment variable:
```bash
export TELEGRAM_API_TOKEN="your-api-token-here"
```

3. Build the project:
```bash
mvn clean package
```

### Running the Application

#### CLI Mode

Send an SMS directly from the command line:

```bash
# Send SMS
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar send +1234567890 123456

# Check send ability (balance and status)
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar status

# View metrics
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar metrics

# Show help
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar help
```

#### REST API Mode

Start the server (runs on port 8080 by default):

```bash
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar
```

The REST API will be available at `http://localhost:8080`

### Using Maven

```bash
# Run in CLI mode
mvn spring-boot:run -Dspring-boot.run.arguments="send +1234567890 123456"

# Run in REST API mode
mvn spring-boot:run
```

## Configuration

### Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `TELEGRAM_API_TOKEN` | Yes | - | Your Telegram Gateway API token |
| `TELEGRAM_API_URL` | No | `https://gatewayapi.telegram.org` | API base URL |
| `TELEGRAM_CALLBACK_URL` | No | - | Callback URL for delivery notifications |
| `SMS_ANALYTICS_ENABLED` | No | `true` | Enable/disable metrics tracking |
| `SMS_ANALYTICS_MAX_RECORDS` | No | `10000` | Max in-memory records |

### Application Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: telegram-sms-sender

server:
  port: 8080

telegram:
  api:
    url: ${TELEGRAM_API_URL:https://gatewayapi.telegram.org}
    token: ${TELEGRAM_API_TOKEN:}
  callback-url: ${TELEGRAM_CALLBACK_URL:}
  http-client:
    connect-timeout: 10s
    read-timeout: 30s
    write-timeout: 30s

sms:
  analytics:
    enabled: ${SMS_ANALYTICS_ENABLED:true}
    max-records: ${SMS_ANALYTICS_MAX_RECORDS:10000}
```

## REST API Endpoints

### Send SMS

**POST** `/api/v1/sms/send`

Send an SMS verification code using a JSON request body.

```bash
curl -X POST http://localhost:8080/api/v1/sms/send \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "+1234567890",
    "code": "123456"
  }'
```

**Response:**
```json
{
  "requestId": "abc123xyz",
  "phoneNumber": "+1234567890",
  "requestCost": 0.01,
  "remainingBalance": 10.50
}
```

### Send SMS (Simple)

**GET** `/api/v1/sms/send?phoneNumber=+1234567890&code=123456`

Alternative endpoint using query parameters.

```bash
curl "http://localhost:8080/api/v1/sms/send?phoneNumber=%2B1234567890&code=123456"
```

### Check Send Ability

**GET** `/api/v1/sms/status`

Check account balance and send ability.

```bash
curl http://localhost:8080/api/v1/sms/status
```

### Get Metrics

**GET** `/api/v1/sms/metrics`

Retrieve current SMS metrics and analytics.

```bash
curl http://localhost:8080/api/v1/sms/metrics
```

**Response:**
```json
{
  "totalSent": 100,
  "totalDelivered": 95,
  "totalFailed": 5,
  "totalCost": 1.50,
  "currentBalance": 50.00,
  "deliveryRate": 95.0,
  "failureRate": 5.0
}
```

### Record Delivery

**POST** `/api/v1/sms/delivery/{requestId}`

Webhook endpoint for Telegram to notify about SMS delivery.

```bash
curl -X POST http://localhost:8080/api/v1/sms/delivery/abc123xyz
```

### Health Check

**GET** `/api/v1/sms/health`

Simple health check endpoint.

```bash
curl http://localhost:8080/api/v1/sms/health
```

## Monitoring & Metrics

### Spring Boot Actuator Endpoints

The application exposes several Actuator endpoints:

- `/actuator/health` - Application health status
- `/actuator/info` - Application information
- `/actuator/metrics` - All Micrometer metrics
- `/actuator/prometheus` - Prometheus-formatted metrics

```bash
# Health check
curl http://localhost:8080/actuator/health

# View all metrics
curl http://localhost:8080/actuator/metrics

# Specific metric (SMS sent count)
curl http://localhost:8080/actuator/metrics/sms.sent

# Prometheus format (for Grafana integration)
curl http://localhost:8080/actuator/prometheus
```

### Custom Metrics

The application tracks the following custom metrics:

| Metric Name | Type | Description |
|-------------|------|-------------|
| `sms.sent` | Counter | Total SMS messages sent |
| `sms.delivered` | Counter | Total SMS messages delivered |
| `sms.failed` | Counter | Total SMS messages failed |
| `sms.send.duration` | Timer | Duration of SMS send operations |
| `sms.cost.total` | Gauge | Total cost in USD |
| `sms.balance.current` | Gauge | Current account balance |

## Validation

### Phone Number Format

Must be in **E.164** format:
- Starts with `+`
- Followed by 1-15 digits
- No spaces or special characters

**Examples:**
- ✅ `+1234567890` (US)
- ✅ `+998901234567` (Uzbekistan)
- ❌ `1234567890` (missing +)
- ❌ `+0234567890` (can't start with 0)

### Verification Code Format

- **4-6 digits** only
- No letters or special characters

**Examples:**
- ✅ `1234`
- ✅ `123456`
- ❌ `123` (too short)
- ❌ `1234567` (too long)
- ❌ `abcd` (not digits)

## Error Handling

The application provides consistent error responses:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation failed",
  "message": "Phone number must be in E.164 format",
  "path": "/api/v1/sms/send",
  "apiStatusCode": null,
  "apiResponseBody": null
}
```

### Error Codes

| HTTP Status | Error Type | Description |
|-------------|------------|-------------|
| 400 | Validation Error | Invalid request format or parameters |
| 502 | API Error (5xx) | Telegram Gateway API returned a server error |
| 400 | API Error (4xx) | Telegram Gateway API returned a client error |
| 503 | Network Error | Connection timeout or network failure |
| 500 | Internal Error | Unexpected application error |

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=SmsServiceTest
mvn test -Dtest=SmsControllerTest
```

### Test Coverage

The project includes:
- **Unit Tests** - Service layer tests with mocked dependencies
- **Integration Tests** - Controller tests with MockMvc
- **Test Examples** - Demonstrates Spring Boot testing best practices

## Development

### Building

```bash
# Clean and build
mvn clean package

# Build without tests
mvn clean package -DskipTests

# Install to local repository
mvn clean install
```

### Code Quality

```bash
# Compile
mvn compile

# Run tests
mvn test

# Verify (runs tests and checks)
mvn verify
```

### IDE Setup

**IntelliJ IDEA:**
1. Enable annotation processing for Lombok:
   - Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - Check "Enable annotation processing"
2. Install Lombok plugin from the marketplace

**VS Code:**
1. Install "Extension Pack for Java"
2. Install "Lombok Annotations Support"

## Production Deployment

### Docker

Create a `Dockerfile`:

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/telegram-sms-sender-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t telegram-sms-sender .
docker run -p 8080:8080 \
  -e TELEGRAM_API_TOKEN=your-token \
  telegram-sms-sender
```

### Kubernetes

Example deployment:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: telegram-sms-sender
spec:
  replicas: 3
  selector:
    matchLabels:
      app: telegram-sms-sender
  template:
    metadata:
      labels:
        app: telegram-sms-sender
    spec:
      containers:
      - name: app
        image: telegram-sms-sender:latest
        ports:
        - containerPort: 8080
        env:
        - name: TELEGRAM_API_TOKEN
          valueFrom:
            secretKeyRef:
              name: telegram-secrets
              key: api-token
```

### Monitoring Integration

**Prometheus + Grafana:**

1. Configure Prometheus to scrape the `/actuator/prometheus` endpoint
2. Import a Spring Boot dashboard in Grafana
3. Create custom dashboards for SMS metrics

## Migration from Old Version

This version is a **complete refactor** from the previous implementation. Key changes:

### Before (Old Version)
- Manual dependency management with `new` keyword
- OkHttp for HTTP requests
- Typesafe Config for configuration
- No REST API
- Manual resource management
- No tests

### After (Spring Boot 3)
- ✅ Dependency injection with Spring
- ✅ Reactive WebClient with auto-retry
- ✅ Spring `@ConfigurationProperties`
- ✅ Full REST API with OpenAPI
- ✅ Automatic resource management
- ✅ Comprehensive test coverage
- ✅ Micrometer metrics
- ✅ Production-ready with Actuator

## Troubleshooting

### Common Issues

**Issue:** `TELEGRAM_API_TOKEN` not found
```
Solution: Export the environment variable before running:
export TELEGRAM_API_TOKEN="your-token"
```

**Issue:** Connection timeout
```
Solution: Increase timeout in application.yml:
telegram:
  http-client:
    connect-timeout: 30s
    read-timeout: 60s
```

**Issue:** Port 8080 already in use
```
Solution: Change port in application.yml or use environment variable:
server:
  port: 8081
```

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Create an issue on GitHub
- Contact: support@kapitalbank.com

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Acknowledgments

- [Telegram Gateway API](https://core.telegram.org/gateway/api) - SMS Gateway documentation
- [Spring Boot](https://spring.io/projects/spring-boot) - Application framework
- [Micrometer](https://micrometer.io/) - Metrics and observability
