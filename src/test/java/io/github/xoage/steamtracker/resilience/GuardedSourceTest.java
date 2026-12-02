package io.github.xoage.steamtracker.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.RateLimitDecision;
import io.github.xoage.steamtracker.domain.RateLimitExceededException;
import io.github.xoage.steamtracker.domain.RateLimiter;
import io.github.xoage.steamtracker.domain.Source;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class GuardedSourceTest {

    private final AtomicInteger guardCalls = new AtomicInteger();
    private final AtomicInteger delegateCalls = new AtomicInteger();

    private final Source<Integer, String> delegate = key -> {
        delegateCalls.incrementAndGet();
        return "значение-" + key;
    };

    @Test
    void callGoesThroughGuard() {
        CallGuard counting = new CallGuard() {
            @Override
            public <T> T execute(Supplier<T> action) {
                guardCalls.incrementAndGet();
                return action.get();
            }
        };

        assertThat(new GuardedSource<>(delegate, counting).get(7)).isEqualTo("значение-7");
        assertThat(guardCalls).hasValue(1);
    }

    @Test
    void allowedRateLimiterPassesCallThrough() {
        RateLimiter allow = () -> new RateLimitDecision.Allowed(5);

        assertThat(new GuardedSource<>(delegate, allow.asGuard()).get(1)).isEqualTo("значение-1");
        assertThat(delegateCalls).hasValue(1);
    }

    @Test
    void rejectedRateLimiterBlocksCallBeforeDelegate() {
        RateLimiter deny = () -> new RateLimitDecision.Rejected(Duration.ofSeconds(3));
        var source = new GuardedSource<>(delegate, deny.asGuard());

        assertThatThrownBy(() -> source.get(1)).isInstanceOf(RateLimitExceededException.class);
        assertThat(delegateCalls).hasValue(0);
    }

    @Test
    void guardsCanBeChainedOuterFirst() {
        StringBuilder order = new StringBuilder();
        CallGuard outer = tracing("A", order);
        CallGuard inner = tracing("B", order);

        new GuardedSource<>(delegate, CallGuard.chain(outer, inner)).get(1);

        assertThat(order).hasToString("A>B>");
    }

    private static CallGuard tracing(String name, StringBuilder order) {
        return new CallGuard() {
            @Override
            public <T> T execute(Supplier<T> action) {
                order.append(name).append('>');
                return action.get();
            }
        };
    }
}