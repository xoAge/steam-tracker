package io.github.xoage.steamtracker.notification.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

/** DTO тела запроса sendMessage.*/
record SendMessageRequest(@JsonProperty("chat_id") String chatId, String text) {
}
