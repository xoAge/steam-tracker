package io.github.xoage.steamtracker.steam;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки клиента Steam.*/
@ConfigurationProperties("steam.api")
public record SteamApiProperties(String baseUrl, Duration connectTimeout, Duration readTimeout) {
}

