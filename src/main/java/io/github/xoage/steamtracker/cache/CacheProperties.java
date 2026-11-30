package io.github.xoage.steamtracker.cache;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Время жизни кэша ответов.*/
@ConfigurationProperties("steam.cache")
public record CacheProperties(Duration playersTtl, Duration priceTtl) {
}