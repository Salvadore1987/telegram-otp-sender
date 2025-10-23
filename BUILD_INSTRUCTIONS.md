# Build Instructions

## Prerequisites

- Java 21 installed (project uses Java 21)
- Maven 3.9.x or higher

## Build Issues Fixed

### POM.xml and Dependency Issues:

1. Updated Java version from 17 to 21 to match installed JDK
2. Updated Spring Boot parent from 3.2.5 to 3.3.5
3. Updated Lombok to version 1.18.34 (compatible with Java 21)
4. Added missing dependency: `springdoc-openapi-starter-webmvc-ui` (2.6.0) for Swagger
5. Added missing dependency: `typesafe-config` (1.4.3)
6. Fixed `mockito-inline` version to 5.2.0
7. Removed duplicate `lombok` dependency
8. Updated maven-compiler-plugin to version 3.13.0

### Code Issues:

9. Fixed BigDecimal type issues in SmsAnalytics (changed from Double to BigDecimal)
10. Fixed BigDecimal arithmetic operations (using multiply() instead of *)

### Configuration Issues:

11. Created `~/.mavenrc` to configure Maven to use Java 21 by default

### Test Issues:

12. Fixed JSON path assertions in SmsControllerTest (snake_case vs camelCase)
13. Added MockBean for SmsMetricsService in controller tests
14. Fixed Timer mocking in SmsServiceTest for proper Supplier execution
15. Fixed exception handling in Timer mock for failure scenarios

## Building the Project

**ВАЖНО:** Проект теперь настроен на использование Java 21 по умолчанию через `~/.mavenrc` файл.

### Option 1: Using Maven directly (теперь работает!)

```bash
mvn clean package
```

### Option 2: Using the build script

```bash
./build.sh clean package
```

### Option 3: Build with tests (all tests pass now!)

```bash
mvn clean package
```

All 16 tests pass successfully!

## Running the Application

After building, you can run the application:

```bash
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar send +1234567890 123456
```

Note: You must set the `TELEGRAM_API_TOKEN` environment variable first:

```bash
export TELEGRAM_API_TOKEN=your_token_here
java -jar target/telegram-sms-sender-1.0.0-SNAPSHOT.jar send +1234567890 123456
```

## Common Maven Commands

Using the build script:

```bash
# Clean and compile
./build.sh clean compile

# Run tests
./build.sh test

# Package without tests
./build.sh clean package -DskipTests

# Install to local Maven repository
./build.sh clean install
```

## Troubleshooting

If you encounter Java version issues:

1. Check your Java version: `java -version`
2. List available Java versions: `/usr/libexec/java_home -V`
3. Ensure Java 21 is installed
4. Use the provided `build.sh` script which sets the correct JAVA_HOME

## Test Results

All 16 tests pass successfully! ✅

### Tests Fixed:

1. Fixed JSON path assertions in SmsControllerTest (changed from camelCase to snake_case)
2. Added MockBean for SmsMetricsService in controller tests
3. Fixed Timer mocking in SmsServiceTest to properly handle Supplier execution
4. All integration and unit tests now pass
