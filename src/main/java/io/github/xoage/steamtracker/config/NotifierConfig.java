package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.domain.Notifier;
import io.github.xoage.steamtracker.http.RestClients;
import io.github.xoage.steamtracker.notification.AlertProperties;
import io.github.xoage.steamtracker.notification.LoggingNotifier;
import io.github.xoage.steamtracker.notification.telegram.TelegramNotifier;
import io.github.xoage.steamtracker.notification.telegram.TelegramProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;
import org.springframework.web.client.RestClient;

/** Выбирает канал уведомлений: Telegram, если включён, иначе лог.*/
@Configuration
@EnableConfigurationProperties({TelegramProperties.class, AlertProperties.class})
public class NotifierConfig {

    @Bean
    @ConditionalOnProperty(prefix = "steam.telegram", name = "enabled", havingValue = "true")
    Notifier telegramNotifier(TelegramProperties props) {
        Assert.hasText(props.botToken(), "steam.telegram.bot-token обязателен, когда Telegram включён");
        Assert.hasText(props.chatId(), "steam.telegram.chat-id обязателен, когда Telegram включён");
        RestClient client = RestClients.build(props.baseUrl() + "/bot" + props.botToken(),
                props.connectTimeout(), props.readTimeout());
        return new TelegramNotifier(client, props.chatId());
    }

    @Bean
    @ConditionalOnProperty(prefix = "steam.telegram", name = "enabled", havingValue = "false", matchIfMissing = true)
    Notifier loggingNotifier() {
        return new LoggingNotifier();
    }
}