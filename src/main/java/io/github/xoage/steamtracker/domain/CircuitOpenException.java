package io.github.xoage.steamtracker.domain;

import java.time.Duration;

/** Circuit breaker разомкнут: запрос к Steam не отправлялся.*/
public class CircuitOpenException extends RuntimeException {

    private final Duration retryAfter;

    public CircuitOpenException(Duration retryAfter) {
        super("Circuit breaker разомкнут, повторить через " + retryAfter.toMillis() + " мс");
        this.retryAfter = retryAfter;
    }

    public Duration retryAfter() {
        return retryAfter;
    }
}