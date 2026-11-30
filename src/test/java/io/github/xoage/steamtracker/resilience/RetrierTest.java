package io.github.xoage.steamtracker.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.TransientFailure;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class RetrierTest {

    private final List<Duration> sleeps = new ArrayList<>();
    private final AtomicInteger calls = new AtomicInteger();
    private final BackoffStrategy backoff = attempt -> Duration.ofMillis(100L * attempt);

    private Retrier retrier(Duration maxDelay) {
        return new Retrier(3, maxDelay, backoff, sleeps::add);
    }

    private Supplier<String> failingTimes(int failures, RuntimeException error) {
        return () -> {
            if (calls.incrementAndGet() <= failures) {
                throw error;
            }
            return "ok";
        };
    }

    @Test
    void returnsImmediatelyOnSuccess() {
        assertThat(retrier(Duration.ofSeconds(10)).execute(failingTimes(0, new IllegalStateException())))
                .isEqualTo("ok");

        assertThat(calls).hasValue(1);
        assertThat(sleeps).isEmpty();
    }

    @Test
    void retriesTransientFailureUntilSuccess() {
        var result = retrier(Duration.ofSeconds(10)).execute(failingTimes(2, new TransientError(Duration.ZERO)));

        assertThat(result).isEqualTo("ok");
        assertThat(calls).hasValue(3);
        assertThat(sleeps).containsExactly(Duration.ofMillis(100), Duration.ofMillis(200));
    }

    @Test
    void givesUpAfterMaxAttemptsAndRethrowsLastError() {
        var error = new TransientError(Duration.ZERO);

        assertThatThrownBy(() -> retrier(Duration.ofSeconds(10)).execute(failingTimes(10, error)))
                .isSameAs(error);
        assertThat(calls).hasValue(3);
        assertThat(sleeps).hasSize(2);
    }

    @Test
    void doesNotRetryPermanentFailure() {
        assertThatThrownBy(() -> retrier(Duration.ofSeconds(10)).execute(failingTimes(10, new IllegalStateException())))
                .isInstanceOf(IllegalStateException.class);
        assertThat(calls).hasValue(1);
        assertThat(sleeps).isEmpty();
    }

    @Test
    void honorsRetryAfterWhenLongerThanBackoff() {
        retrier(Duration.ofSeconds(10)).execute(failingTimes(1, new TransientError(Duration.ofSeconds(5))));

        assertThat(sleeps).containsExactly(Duration.ofSeconds(5));
    }

    @Test
    void capsRetryAfterByMaxDelay() {
        retrier(Duration.ofSeconds(1)).execute(failingTimes(1, new TransientError(Duration.ofSeconds(5))));

        assertThat(sleeps).containsExactly(Duration.ofSeconds(1));
    }

    private static class TransientError extends RuntimeException implements TransientFailure {

        private final Duration retryAfter;

        TransientError(Duration retryAfter) {
            super("временный сбой");
            this.retryAfter = retryAfter;
        }

        @Override
        public Duration retryAfter() {
            return retryAfter;
        }
    }
}