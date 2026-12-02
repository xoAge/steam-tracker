package io.github.xoage.steamtracker.steam;

import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

/** место, где решается, какой сбой Steam временный, а какой постоянный.*/
final class SteamErrorTranslator {

    private SteamErrorTranslator() {
    }

    static SteamApiException translate(String message, RestClientException cause) {
        return switch (cause) {
            case HttpClientErrorException.TooManyRequests tooMany ->
                    new SteamTransientException(message, cause, retryAfter(tooMany.getResponseHeaders()));
            case HttpServerErrorException server -> new SteamTransientException(message, cause, Duration.ZERO);
            case ResourceAccessException access -> new SteamTransientException(message, cause, Duration.ZERO);
            default -> new SteamApiException(message, cause);
        };
    }

    /** Выполняет вызов Steam и превращает любой сбой RestClient в SteamApiException.*/
    static <T> T call(String message, Supplier<T> action) {
        try {
            return action.get();
        } catch (RestClientException e) {
            throw translate(message, e);
        }
    }

    private static Duration retryAfter(HttpHeaders headers) {
        return Optional.ofNullable(headers)
                .map(h -> h.getFirst(HttpHeaders.RETRY_AFTER))
                .map(SteamErrorTranslator::parseSeconds)
                .orElse(Duration.ZERO);
    }

    private static Duration parseSeconds(String raw) {
        try {
            return Duration.ofSeconds(Long.parseLong(raw.trim()));
        } catch (NumberFormatException e) {
            return Duration.ZERO;
        }
    }
}