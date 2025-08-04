package com.example.actuatorlab.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component
public class ExternalApiHealthIndicator implements HealthIndicator {

    private final WebClient webClient;

    public ExternalApiHealthIndicator(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("https://httpbin.org")
                .build();
    }

    @Override
    public Health health() {
        try {
            // Check external API with timeout
            String response = webClient.get()
                    .uri("/status/200")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            return Health.up()
                    .withDetail("external-api", "httpbin.org")
                    .withDetail("response", "OK")
                    .withDetail("response-time", "Under 5 seconds")
                    .build();

        } catch (Exception e) {
            return Health.down()
                    .withDetail("external-api", "httpbin.org")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}