package io.github.xoage.steamtracker.resilience;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки circuit breaker.*/
@ConfigurationProperties("steam.circuit-breaker")
public record CircuitBreakerProperties(int failureThreshold, Duration openDuration) {
}