package io.github.xoage.steamtracker.resilience;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки повторных попыток.*/
@ConfigurationProperties("steam.retry")
public record RetryProperties(int maxAttempts, Duration initialDelay, Duration maxDelay) {
}