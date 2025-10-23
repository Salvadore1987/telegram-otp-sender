package com.kapitalbank.sms.analytics;

import com.kapitalbank.sms.model.SmsResponse;
import com.kapitalbank.sms.model.SmsStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for tracking SMS sending analytics and metrics
 */
public class SmsAnalytics {
    private static final Logger logger = LoggerFactory.getLogger(SmsAnalytics.class);
    private static final Logger analyticsLogger = LoggerFactory.getLogger("SMS_ANALYTICS");
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AtomicInteger totalSent = new AtomicInteger(0);
    private final AtomicInteger totalDelivered = new AtomicInteger(0);
    private final AtomicInteger totalFailed = new AtomicInteger(0);
    private final AtomicLong totalCost = new AtomicLong(0);

    private final ConcurrentHashMap<String, SmsRecord> smsRecords = new ConcurrentHashMap<>();

    /**
     * Records a successful SMS send
     */
    public void recordSmsSent(String phoneNumber, String code, SmsResponse response) {
        totalSent.incrementAndGet();

        SmsRecord record = new SmsRecord(
            response.getRequestId(),
            phoneNumber,
            code,
            LocalDateTime.now(),
            SmsStatus.SENT,
            response.getRequestCost()
        );

        smsRecords.put(response.getRequestId(), record);

        if (response.getRequestCost() != null) {
            totalCost.addAndGet(response.getRequestCost().multiply(BigDecimal.valueOf(100)).longValue());
        }

        analyticsLogger.info("SMS_SENT | RequestID: {} | Phone: {} | Cost: {} | Balance: {}",
            response.getRequestId(),
            phoneNumber,
            response.getRequestCost(),
            response.getRemainingBalance());

        logger.debug("Recorded SMS sent: {}", record);
    }

    /**
     * Records a failed SMS send
     */
    public void recordSmsFailed(String phoneNumber, String code, String reason) {
        totalFailed.incrementAndGet();

        analyticsLogger.error("SMS_FAILED | Phone: {} | Reason: {}",
            phoneNumber,
            reason);

        logger.warn("SMS send failed for phone: {}, reason: {}", phoneNumber, reason);
    }

    /**
     * Records SMS delivery confirmation
     */
    public void recordSmsDelivered(String requestId) {
        totalDelivered.incrementAndGet();

        SmsRecord record = smsRecords.get(requestId);
        if (record != null) {
            record.setStatus(SmsStatus.DELIVERED);
            record.setDeliveredAt(LocalDateTime.now());
        }

        analyticsLogger.info("SMS_DELIVERED | RequestID: {}", requestId);
        logger.debug("SMS delivered: {}", requestId);
    }

    /**
     * Gets current analytics summary
     */
    public String getAnalyticsSummary() {
        double averageCost = totalSent.get() > 0
            ? (totalCost.get() / 100.0) / totalSent.get()
            : 0.0;

        return String.format(
            "SMS Analytics Summary:%n" +
            "  Total Sent: %d%n" +
            "  Total Delivered: %d%n" +
            "  Total Failed: %d%n" +
            "  Total Cost: %.2f%n" +
            "  Average Cost: %.4f%n" +
            "  Success Rate: %.2f%%%n",
            totalSent.get(),
            totalDelivered.get(),
            totalFailed.get(),
            totalCost.get() / 100.0,
            averageCost,
            totalSent.get() > 0 ? (100.0 * (totalSent.get() - totalFailed.get()) / totalSent.get()) : 0.0
        );
    }

    /**
     * Gets metrics for monitoring
     */
    public SmsMetrics getMetrics() {
        return new SmsMetrics(
            totalSent.get(),
            totalDelivered.get(),
            totalFailed.get(),
            totalCost.get() / 100.0
        );
    }

    /**
     * Internal record of an SMS send
     */
    private static class SmsRecord {
        private final String requestId;
        private final String phoneNumber;
        private final String code;
        private final LocalDateTime sentAt;
        private SmsStatus status;
        private LocalDateTime deliveredAt;
        private final BigDecimal cost;

        public SmsRecord(String requestId, String phoneNumber, String code,
                        LocalDateTime sentAt, SmsStatus status, BigDecimal cost) {
            this.requestId = requestId;
            this.phoneNumber = phoneNumber;
            this.code = code;
            this.sentAt = sentAt;
            this.status = status;
            this.cost = cost;
        }

        public void setStatus(SmsStatus status) {
            this.status = status;
        }

        public void setDeliveredAt(LocalDateTime deliveredAt) {
            this.deliveredAt = deliveredAt;
        }

        @Override
        public String toString() {
            return "SmsRecord{" +
                    "requestId='" + requestId + '\'' +
                    ", phoneNumber='" + phoneNumber + '\'' +
                    ", sentAt=" + sentAt +
                    ", status=" + status +
                    ", cost=" + cost +
                    '}';
        }
    }

    /**
     * Immutable metrics snapshot
     */
    public static class SmsMetrics {
        private final int totalSent;
        private final int totalDelivered;
        private final int totalFailed;
        private final double totalCost;

        public SmsMetrics(int totalSent, int totalDelivered, int totalFailed, double totalCost) {
            this.totalSent = totalSent;
            this.totalDelivered = totalDelivered;
            this.totalFailed = totalFailed;
            this.totalCost = totalCost;
        }

        public int getTotalSent() { return totalSent; }
        public int getTotalDelivered() { return totalDelivered; }
        public int getTotalFailed() { return totalFailed; }
        public double getTotalCost() { return totalCost; }

        public double getSuccessRate() {
            return totalSent > 0 ? (100.0 * (totalSent - totalFailed) / totalSent) : 0.0;
        }
    }
}
