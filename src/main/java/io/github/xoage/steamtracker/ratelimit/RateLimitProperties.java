package io.github.xoage.steamtracker.ratelimit;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Лимиты запросов к двум хостам Steam.*/
@ConfigurationProperties("steam.rate-limit")
public record RateLimitProperties(Rule api, Rule store) {

    public record Rule(int limit, Duration window) {
    }
}