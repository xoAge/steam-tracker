package io.github.xoage.steamtracker.resilience;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.CircuitOpenException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
Circuit breaker: Closed (считаем подряд идущие сбои) - Open (отказываем сразу)
- HalfOpen (одна пробная попытка) - Closed или снова Open. Состояние защищено монитором.
 */
public class CircuitBreaker implements CallGuard {

    private static final Logger log = LoggerFactory.getLogger(CircuitBreaker.class);

    private sealed interface State {
    }

    private record Closed(int failures) implements State {
    }

    private record Open(Instant until) implements State {
    }

    private record HalfOpen() implements State {
    }

    private final int failureThreshold;
    private final Duration openDuration;
    private final Clock clock;
    private final Predicate<RuntimeException> countsAsFailure;

    private State state = new Closed(0);

    public CircuitBreaker(int failureThreshold, Duration openDuration, Clock clock,
                          Predicate<RuntimeException> countsAsFailure) {
        this.failureThreshold = failureThreshold;
        this.openDuration = openDuration;
        this.clock = clock;
        this.countsAsFailure = countsAsFailure;
    }

    @Override
    public <T> T execute(Supplier<T> action) {
        admit();
        try {
            T result = action.get();
            onSuccess();
            return result;
        } catch (RuntimeException e) {
            onFailure(e);
            throw e;
        }
    }

    /** Пускает вызов или бросает CircuitOpenException.*/
    private synchronized void admit() {
        state = switch (state) {
            case Open(Instant until) when clock.instant().isBefore(until) ->
                    throw new CircuitOpenException(Duration.between(clock.instant(), until));
            case Open expired -> new HalfOpen();
            case HalfOpen probeInFlight -> throw new CircuitOpenException(openDuration);
            case Closed closed -> closed;
        };
    }

    private synchronized void onSuccess() {
        state = switch (state) {
            case Open stillOpen -> stillOpen;
            default -> new Closed(0);
        };
    }

    private synchronized void onFailure(RuntimeException error) {
        state = countsAsFailure.test(error) ? afterFailure() : afterIgnoredFailure();
    }

    private State afterFailure() {
        return switch (state) {
            case Closed(int failures) when failures + 1 < failureThreshold -> new Closed(failures + 1);
            case Open already -> already;
            case Closed reached -> open();
            case HalfOpen failedProbe -> open();
        };
    }

    /** Сбой, не связанный со Steam, не считается.*/
    private State afterIgnoredFailure() {
        return switch (state) {
            case HalfOpen inconclusiveProbe -> new Open(clock.instant());
            default -> state;
        };
    }

    private State open() {
        log.warn("Circuit breaker разомкнут на {} сек", openDuration.toSeconds());
        return new Open(clock.instant().plus(openDuration));
    }
}