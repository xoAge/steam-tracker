package io.github.xoage.steamtracker.notification.telegram;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки Telegram-бота.*/
@ConfigurationProperties("steam.telegram")
public record TelegramProperties(boolean enabled, String botToken, String chatId,
                                 String baseUrl, Duration connectTimeout, Duration readTimeout) {
}
