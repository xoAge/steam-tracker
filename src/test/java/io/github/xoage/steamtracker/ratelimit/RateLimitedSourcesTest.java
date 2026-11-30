package io.github.xoage.steamtracker.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSource;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSource;
import io.github.xoage.steamtracker.domain.RateLimitDecision;
import io.github.xoage.steamtracker.domain.RateLimitExceededException;
import io.github.xoage.steamtracker.domain.RateLimiter;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class RateLimitedSourcesTest {

    private static final RateLimiter ALLOW = () -> new RateLimitDecision.Allowed(5);
    private static final RateLimiter DENY = () -> new RateLimitDecision.Rejected(Duration.ofSeconds(3));

    private final AtomicInteger calls = new AtomicInteger();

    @Test
    void playersPassThroughWhenAllowed() {
        PlayersSource delegate = appId -> {
            calls.incrementAndGet();
            return new PlayersLookup.Online(10);
        };

        assertThat(new RateLimitedPlayersSource(delegate, ALLOW).currentPlayers(730))
                .isEqualTo(new PlayersLookup.Online(10));
        assertThat(calls).hasValue(1);
    }

    @Test
    void playersBlockedWhenRejected() {
        PlayersSource delegate = appId -> {
            calls.incrementAndGet();
            return new PlayersLookup.Online(10);
        };

        assertThatThrownBy(() -> new RateLimitedPlayersSource(delegate, DENY).currentPlayers(730))
                .isInstanceOf(RateLimitExceededException.class);
        assertThat(calls).hasValue(0);
    }

    @Test
    void priceBlockedWhenRejected() {
        PriceSource delegate = appId -> {
            calls.incrementAndGet();
            return new PriceLookup.Priced(new Price(100, 100, 0, "RUB"));
        };

        assertThatThrownBy(() -> new RateLimitedPriceSource(delegate, DENY).currentPrice(1))
                .isInstanceOf(RateLimitExceededException.class);
        assertThat(calls).hasValue(0);
    }

    @Test
    void pricePassThroughWhenAllowed() {
        PriceSource delegate = appId -> {
            calls.incrementAndGet();
            return new PriceLookup.NoPrice();
        };

        assertThat(new RateLimitedPriceSource(delegate, ALLOW).currentPrice(1))
                .isEqualTo(new PriceLookup.NoPrice());
        assertThat(calls).hasValue(1);
    }
}