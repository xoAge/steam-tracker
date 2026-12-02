package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.http.HttpEndpoint;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки клиента Steam API (префикс steam.api).*/
@ConfigurationProperties("steam.api")
public record SteamApiProperties(String baseUrl, Duration connectTimeout, Duration readTimeout)
        implements HttpEndpoint {
}