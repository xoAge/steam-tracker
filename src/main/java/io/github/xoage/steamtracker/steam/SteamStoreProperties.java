package io.github.xoage.steamtracker.steam;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки клиента магазина Steam. */
@ConfigurationProperties("steam.store")
public record SteamStoreProperties(String baseUrl, String countryCode,
                                   Duration connectTimeout, Duration readTimeout) {
}

