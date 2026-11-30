package io.github.xoage.steamtracker.resilience;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.TransientFailure;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Повторяет вызов при временных сбоях. Постоянные сбои и исчерпание попыток пробрасывает как есть.*/
public class Retrier implements CallGuard {

    private static final Logger log = LoggerFactory.getLogger(Retrier.class);

    private final int maxAttempts;
    private final Duration maxDelay;
    private final BackoffStrategy backoff;
    private final Sleeper sleeper;

    public Retrier(int maxAttempts, Duration maxDelay, BackoffStrategy backoff, Sleeper sleeper) {
        this.maxAttempts = maxAttempts;
        this.maxDelay = maxDelay;
        this.backoff = backoff;
        this.sleeper = sleeper;
    }

    @Override
    public <T> T execute(Supplier<T> action) {
        return attempt(action, 1);
    }

    private <T> T attempt(Supplier<T> action, int number) {
        try {
            return action.get();
        } catch (RuntimeException e) {
            Duration delay = nextDelay(e, number).orElseThrow(() -> e);
            log.warn("Попытка {} из {} не удалась, повтор через {} мс: {}",
                    number, maxAttempts, delay.toMillis(), e.getMessage());
            sleeper.sleep(delay);
            return attempt(action, number + 1);
        }
    }

    private Optional<Duration> nextDelay(RuntimeException error, int number) {
        return Optional.of(error)
                .filter(e -> number < maxAttempts)
                .filter(TransientFailure.class::isInstance)
                .map(TransientFailure.class::cast)
                .map(failure -> delayFor(failure, number));
    }

    private Duration delayFor(TransientFailure failure, int number) {
        Duration wanted = Collections.max(List.of(backoff.delay(number), failure.retryAfter()));
        return Collections.min(List.of(wanted, maxDelay));
    }
}