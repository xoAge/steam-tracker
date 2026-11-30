package io.github.xoage.steamtracker.cache;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSource;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSource;
import io.github.xoage.steamtracker.support.RedisTestSupport;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class CachingSourcesTest {

    private static final Duration TTL = Duration.ofMinutes(1);

    private final RedisResponseCache cache = new RedisResponseCache(RedisTestSupport.newTemplate());
    private final AtomicInteger calls = new AtomicInteger();

    /** Случайный appId, чтобы тесты не видели ключи друг друга в общем Redis.*/
    private final int appId = ThreadLocalRandom.current().nextInt(1_000_000, 2_000_000);

    @Test
    void playersSecondCallComesFromCache() {
        PlayersSource delegate = id -> {
            calls.incrementAndGet();
            return new PlayersLookup.Online(500);
        };
        var source = new CachingPlayersSource(delegate, cache, TTL);

        source.currentPlayers(appId);

        assertThat(source.currentPlayers(appId)).isEqualTo(new PlayersLookup.Online(500));
        assertThat(calls).hasValue(1);
    }

    @Test
    void unknownAppIsCachedToo() {
        PlayersSource delegate = id -> {
            calls.incrementAndGet();
            return new PlayersLookup.UnknownApp();
        };
        var source = new CachingPlayersSource(delegate, cache, TTL);

        source.currentPlayers(appId);
        source.currentPlayers(appId);

        assertThat(calls).hasValue(1);
    }

    @Test
    void priceCacheIsSeparatedByCountry() {
        PriceSource delegate = id -> {
            calls.incrementAndGet();
            return new PriceLookup.Priced(new Price(100, 100, 0, "RUB"));
        };
        var ru = new CachingPriceSource(delegate, cache, TTL, "ru");
        var us = new CachingPriceSource(delegate, cache, TTL, "us");

        ru.currentPrice(appId);
        ru.currentPrice(appId);
        us.currentPrice(appId);

        assertThat(calls).hasValue(2);
    }
}