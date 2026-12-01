package io.github.xoage.steamtracker.notification;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки алертов.*/
@ConfigurationProperties("steam.alerts")
public record AlertProperties(Duration cooldown) {
}