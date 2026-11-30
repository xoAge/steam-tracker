package io.github.xoage.steamtracker.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class RateLimiterTest {

    @Test
    void executesActionWhenAllowed() {
        RateLimiter limiter = () -> new RateLimitDecision.Allowed(1);

        assertThat(limiter.execute(() -> "ok")).isEqualTo("ok");
    }

    @Test
    void doesNotExecuteActionWhenRejected() {
        RateLimiter limiter = () -> new RateLimitDecision.Rejected(Duration.ofSeconds(7));
        AtomicBoolean called = new AtomicBoolean();

        assertThatThrownBy(() -> limiter.execute(() -> {
            called.set(true);
            return "x";
        }))
                .isInstanceOfSatisfying(RateLimitExceededException.class,
                        e -> assertThat(e.retryAfter()).isEqualTo(Duration.ofSeconds(7)));
        assertThat(called).isFalse();
    }
}