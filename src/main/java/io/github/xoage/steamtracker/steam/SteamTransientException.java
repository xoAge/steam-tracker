package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.domain.TransientFailure;
import java.time.Duration;

/** Временный сбой Steam: 429, 5xx, таймаут или обрыв сети.*/
public class SteamTransientException extends SteamApiException implements TransientFailure {

    private final Duration retryAfter;

    public SteamTransientException(String message, Throwable cause, Duration retryAfter) {
        super(message, cause);
        this.retryAfter = retryAfter;
    }

    @Override
    public Duration retryAfter() {
        return retryAfter;
    }
}