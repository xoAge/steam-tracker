package io.github.xoage.steamtracker.steam;

/** Любой сбой при обращении к Steam: сеть, HTTP-ошибка, неожиданный ответ.*/
public class SteamApiException extends RuntimeException {

    public SteamApiException(String message) {
        super(message);
    }

    public SteamApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

