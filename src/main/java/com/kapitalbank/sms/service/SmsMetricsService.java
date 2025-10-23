package com.kapitalbank.sms.service;

import com.kapitalbank.sms.model.SmsResponse;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Service for tracking SMS metrics using Micrometer.
 *
 * Provides production-ready metrics that can be exported to
 * Prometheus, Grafana, or other monitoring systems.
 *
 * Metrics tracked:
 * - Total SMS sent/delivered/failed counts
 * - SMS send duration
 * - Total cost
 * - Current balance
 */
@Slf4j
@Service
public class SmsMetricsService {

    private final Counter smsSentCounter;
    private final Counter smsDeliveredCounter;
    private final Counter smsFailedCounter;
    private final Timer smsSendTimer;
    private final AtomicReference<BigDecimal> totalCost;
    private final AtomicReference<BigDecimal> currentBalance;

    public SmsMetricsService(MeterRegistry meterRegistry) {
        // Counters for SMS events
        this.smsSentCounter = Counter.builder("sms.sent")
                .description("Total number of SMS messages sent")
                .tag("service", "telegram-gateway")
                .register(meterRegistry);

        this.smsDeliveredCounter = Counter.builder("sms.delivered")
                .description("Total number of SMS messages delivered")
                .tag("service", "telegram-gateway")
                .register(meterRegistry);

        this.smsFailedCounter = Counter.builder("sms.failed")
                .description("Total number of SMS messages that failed")
                .tag("service", "telegram-gateway")
                .register(meterRegistry);

        // Timer for tracking send duration
        this.smsSendTimer = Timer.builder("sms.send.duration")
                .description("Duration of SMS send operations")
                .tag("service", "telegram-gateway")
                .register(meterRegistry);

        // Gauges for cost and balance
        this.totalCost = new AtomicReference<>(BigDecimal.ZERO);
        this.currentBalance = new AtomicReference<>(BigDecimal.ZERO);

        meterRegistry.gauge("sms.cost.total", this.totalCost, ref -> ref.get().doubleValue());
        meterRegistry.gauge("sms.balance.current", this.currentBalance, ref -> ref.get().doubleValue());

        log.info("SmsMetricsService initialized with Micrometer");
    }

    /**
     * Records a successfully sent SMS.
     */
    public void recordSmsSent(SmsResponse response) {
        smsSentCounter.increment();

        if (response.getRequestCost() != null) {
            totalCost.updateAndGet(current -> current.add(response.getRequestCost()));
        }

        if (response.getRemainingBalance() != null) {
            currentBalance.set(response.getRemainingBalance());
        }

        log.debug("Recorded SMS sent. Request ID: {}, Cost: {}, Balance: {}",
                response.getRequestId(),
                response.getRequestCost(),
                response.getRemainingBalance());
    }

    /**
     * Records a delivered SMS.
     */
    public void recordSmsDelivered() {
        smsDeliveredCounter.increment();
        log.debug("Recorded SMS delivered");
    }

    /**
     * Records a failed SMS.
     */
    public void recordSmsFailed(String reason) {
        smsFailedCounter.increment();
        log.debug("Recorded SMS failed. Reason: {}", reason);
    }

    /**
     * Gets the timer for tracking send duration.
     * Use with timer.record(() -> {...}) to automatically track timing.
     */
    public Timer getSendTimer() {
        return smsSendTimer;
    }

    /**
     * Gets current metrics summary.
     */
    public MetricsSummary getMetricsSummary() {
        return MetricsSummary.builder()
                .totalSent((long) smsSentCounter.count())
                .totalDelivered((long) smsDeliveredCounter.count())
                .totalFailed((long) smsFailedCounter.count())
                .totalCost(totalCost.get())
                .currentBalance(currentBalance.get())
                .build();
    }

    /**
     * DTO for metrics summary.
     */
    @lombok.Data
    @lombok.Builder
    public static class MetricsSummary {
        private long totalSent;
        private long totalDelivered;
        private long totalFailed;
        private BigDecimal totalCost;
        private BigDecimal currentBalance;

        public double getDeliveryRate() {
            return totalSent > 0 ? (double) totalDelivered / totalSent * 100 : 0.0;
        }

        public double getFailureRate() {
            return totalSent > 0 ? (double) totalFailed / totalSent * 100 : 0.0;
        }

        @Override
        public String toString() {
            return String.format(
                    "SMS Metrics Summary:\n" +
                    "  Total Sent: %d\n" +
                    "  Total Delivered: %d (%.2f%%)\n" +
                    "  Total Failed: %d (%.2f%%)\n" +
                    "  Total Cost: $%.4f\n" +
                    "  Current Balance: $%.4f",
                    totalSent,
                    totalDelivered, getDeliveryRate(),
                    totalFailed, getFailureRate(),
                    totalCost,
                    currentBalance
            );
        }
    }
}
