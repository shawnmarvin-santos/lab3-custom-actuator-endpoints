package com.example.actuatorlab.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class BusinessLogicHealthIndicator implements HealthIndicator {

    private final AtomicLong requestCount = new AtomicLong(0);
    private final AtomicLong errorCount = new AtomicLong(0);

    public void incrementRequestCount() {
        requestCount.incrementAndGet();
    }

    public void incrementErrorCount() {
        errorCount.incrementAndGet();
    }

    @Override
    public Health health() {
        long totalRequests = requestCount.get();
        long totalErrors = errorCount.get();

        if (totalRequests == 0) {
            return Health.unknown()
                    .withDetail("status", "No requests processed yet")
                    .build();
        }

        double errorRate = (double) totalErrors / totalRequests;

        if (errorRate > 0.1) { // More than 10% error rate
            return Health.down()
                    .withDetail("error-rate", String.format("%.2f%%", errorRate * 100))
                    .withDetail("total-requests", totalRequests)
                    .withDetail("total-errors", totalErrors)
                    .build();
        } else if (errorRate > 0.05) { // More than 5% error rate
            return Health.status("DEGRADED")
                    .withDetail("error-rate", String.format("%.2f%%", errorRate * 100))
                    .withDetail("total-requests", totalRequests)
                    .withDetail("total-errors", totalErrors)
                    .build();
        } else {
            return Health.up()
                    .withDetail("error-rate", String.format("%.2f%%", errorRate * 100))
                    .withDetail("total-requests", totalRequests)
                    .withDetail("total-errors", totalErrors)
                    .build();
        }
    }
}