package io.github.xoage.steamtracker.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.CircuitOpenException;
import io.github.xoage.steamtracker.domain.RateLimitExceededException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class CircuitBreakerTest {

    private static final Duration OPEN_FOR = Duration.ofMinutes(1);

    private final MutableClock clock = new MutableClock();
    private final AtomicInteger calls = new AtomicInteger();
    private final CircuitBreaker breaker = new CircuitBreaker(3, OPEN_FOR, clock,
            e -> !(e instanceof RateLimitExceededException));

    private String ok() {
        calls.incrementAndGet();
        return "ok";
    }

    private String boom() {
        calls.incrementAndGet();
        throw new IllegalStateException("сбой");
    }

    private void failOnce() {
        assertThatThrownBy(() -> breaker.execute(this::boom)).isInstanceOf(IllegalStateException.class);
    }

    private void trip() {
        failOnce();
        failOnce();
        failOnce();
    }

    @Test
    void opensAfterThresholdAndRejectsWithoutCallingAction() {
        trip();

        assertThatThrownBy(() -> breaker.execute(this::ok)).isInstanceOf(CircuitOpenException.class);
        assertThat(calls).hasValue(3);
    }

    @Test
    void successResetsFailureCounter() {
        failOnce();
        failOnce();
        breaker.execute(this::ok);
        failOnce();
        failOnce();

        assertThat(breaker.execute(this::ok)).isEqualTo("ok");
    }

    @Test
    void reportsRemainingOpenTime() {
        trip();
        clock.advance(Duration.ofSeconds(20));

        assertThatThrownBy(() -> breaker.execute(this::ok))
                .isInstanceOfSatisfying(CircuitOpenException.class,
                        e -> assertThat(e.retryAfter()).isEqualTo(Duration.ofSeconds(40)));
    }

    @Test
    void closesAfterSuccessfulProbe() {
        trip();
        clock.advance(OPEN_FOR);

        assertThat(breaker.execute(this::ok)).isEqualTo("ok");
        assertThat(breaker.execute(this::ok)).isEqualTo("ok");
    }

    @Test
    void reopensWhenProbeFails() {
        trip();
        clock.advance(OPEN_FOR);

        failOnce();

        assertThatThrownBy(() -> breaker.execute(this::ok)).isInstanceOf(CircuitOpenException.class);
    }

    @Test
    void rejectsSecondCallWhileProbeIsInFlight() {
        trip();
        clock.advance(OPEN_FOR);

        assertThatThrownBy(() -> breaker.execute(() -> breaker.execute(this::ok)))
                .isInstanceOf(CircuitOpenException.class);
    }

    @Test
    void ignoresRateLimitRejections() {
        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> breaker.execute(() -> {
                throw new RateLimitExceededException(Duration.ofSeconds(1));
            })).isInstanceOf(RateLimitExceededException.class);
        }

        assertThat(breaker.execute(this::ok)).isEqualTo("ok");
    }

    private static class MutableClock extends Clock {

        private Instant now = Instant.parse("2026-11-29T12:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}