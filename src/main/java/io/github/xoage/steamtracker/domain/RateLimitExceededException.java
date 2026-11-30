package io.github.xoage.steamtracker.domain;

import java.time.Duration;

/** Лимит запросов исчерпан.*/
public class RateLimitExceededException extends RuntimeException {

    private final Duration retryAfter;

    public RateLimitExceededException(Duration retryAfter) {
        super("Лимит запросов исчерпан, повторить через " + retryAfter.toMillis() + " мс");
        this.retryAfter = retryAfter;
    }

    public Duration retryAfter() {
        return retryAfter;
    }
}