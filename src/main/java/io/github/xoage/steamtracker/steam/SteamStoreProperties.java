package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.http.HttpEndpoint;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки клиента магазина Steam (префикс steam.store).*/
@ConfigurationProperties("steam.store")
public record SteamStoreProperties(String baseUrl, String countryCode,
                                   Duration connectTimeout, Duration readTimeout) implements HttpEndpoint {
}