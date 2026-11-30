package io.github.xoage.steamtracker.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class ExponentialJitterBackoffTest {

    private static final Duration INITIAL = Duration.ofMillis(500);
    private static final Duration MAX = Duration.ofSeconds(2);

    @Test
    void minimumIsHalfOfCeiling() {
        var backoff = new ExponentialJitterBackoff(INITIAL, MAX, () -> 0.0);

        assertThat(backoff.delay(1)).isEqualTo(Duration.ofMillis(250));
        assertThat(backoff.delay(2)).isEqualTo(Duration.ofMillis(500));
    }

    @Test
    void maximumIsCeiling() {
        var backoff = new ExponentialJitterBackoff(INITIAL, MAX, () -> 1.0);

        assertThat(backoff.delay(1)).isEqualTo(Duration.ofMillis(500));
        assertThat(backoff.delay(2)).isEqualTo(Duration.ofMillis(1000));
    }

    @Test
    void ceilingIsCappedByMaxDelay() {
        var backoff = new ExponentialJitterBackoff(INITIAL, MAX, () -> 1.0);

        assertThat(backoff.delay(5)).isEqualTo(MAX);
    }

    @Test
    void hugeAttemptNumberDoesNotOverflow() {
        var backoff = new ExponentialJitterBackoff(INITIAL, MAX, () -> 1.0);

        assertThat(backoff.delay(500)).isEqualTo(MAX);
    }
}