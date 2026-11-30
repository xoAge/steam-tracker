package io.github.xoage.steamtracker.notification.telegram;

import io.github.xoage.steamtracker.domain.NotificationException;
import io.github.xoage.steamtracker.domain.Notifier;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** Отправка через Bot API.*/
public class TelegramNotifier implements Notifier {

    private static final String SEND_MESSAGE = "/sendMessage";

    private final RestClient restClient;
    private final String chatId;

    public TelegramNotifier(RestClient restClient, String chatId) {
        this.restClient = restClient;
        this.chatId = chatId;
    }

    @Override
    public void send(String text) {
        try {
            restClient.post()
                    .uri(SEND_MESSAGE)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new SendMessageRequest(chatId, text))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            throw new NotificationException("Telegram отклонил сообщение: HTTP " + e.getStatusCode().value());
        } catch (RestClientException e) {
            throw new NotificationException("Не удалось связаться с Telegram: " + e.getClass().getSimpleName());
        }
    }
}
