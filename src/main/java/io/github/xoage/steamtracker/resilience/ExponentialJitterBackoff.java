package io.github.xoage.steamtracker.resilience;

import java.time.Duration;
import java.util.function.DoubleSupplier;

/** Потолок удваивается с каждой попыткой; пауза = половина потолка + случайная часть второй половины. */
public class ExponentialJitterBackoff implements BackoffStrategy {

    private static final int MAX_SHIFT = 20;

    private final Duration initial;
    private final Duration max;
    private final DoubleSupplier random;

    public ExponentialJitterBackoff(Duration initial, Duration max, DoubleSupplier random) {
        this.initial = initial;
        this.max = max;
        this.random = random;
    }

    @Override
    public Duration delay(int attempt) {
        long ceilingMs = Math.min(max.toMillis(), initial.toMillis() << Math.min(attempt - 1, MAX_SHIFT));
        long half = ceilingMs / 2;
        return Duration.ofMillis(half + (long) (half * random.getAsDouble()));
    }
}