package io.github.xoage.steamtracker.domain;

import java.util.function.Supplier;

/** Порт: ограничитель частоты запросов.*/
@FunctionalInterface
public interface RateLimiter {

    RateLimitDecision tryAcquire();

    /** Выполняет действие, если лимит позволяет, иначе бросает RateLimitExceededException.*/
    default <T> T execute(Supplier<T> action) {
        return switch (tryAcquire()) {
            case RateLimitDecision.Allowed allowed -> action.get();
            case RateLimitDecision.Rejected(var retryAfter) -> throw new RateLimitExceededException(retryAfter);
        };
    }

    default CallGuard asGuard() {
        return this::execute;
    }
}