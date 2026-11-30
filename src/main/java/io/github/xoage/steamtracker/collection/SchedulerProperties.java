package io.github.xoage.steamtracker.collection;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки блокировки планировщика.*/
@ConfigurationProperties("steam.scheduler")
public record SchedulerProperties(Duration lockLease) {
}
