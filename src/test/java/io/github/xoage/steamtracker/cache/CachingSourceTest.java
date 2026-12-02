package io.github.xoage.steamtracker.cache;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.Source;
import io.github.xoage.steamtracker.support.RedisTestSupport;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class CachingSourceTest {

    private static final Duration TTL = Duration.ofMinutes(1);

    private final RedisResponseCache cache = new RedisResponseCache(RedisTestSupport.newTemplate());
    private final AtomicInteger calls = new AtomicInteger();
    /** Случайный appId, чтобы тесты не видели ключи друг друга в общем Redis.*/
    private final int appId = ThreadLocalRandom.current().nextInt(1_000_000, 2_000_000);

    private CachingSource<Integer, PlayersLookup> players(PlayersLookup value, String keyPrefix) {
        Source<Integer, PlayersLookup> delegate = id -> {
            calls.incrementAndGet();
            return value;
        };
        return new CachingSource<>(delegate, cache, TTL, id -> keyPrefix + id, new PlayersLookupCodec());
    }

    @Test
    void secondCallComesFromCache() {
        var source = players(new PlayersLookup.Online(500), "test:players:");

        source.get(appId);

        assertThat(source.get(appId)).isEqualTo(new PlayersLookup.Online(500));
        assertThat(calls).hasValue(1);
    }

    @Test
    void unknownAppIsCachedToo() {
        var source = players(new PlayersLookup.UnknownApp(), "test:unknown:");

        source.get(appId);
        source.get(appId);

        assertThat(calls).hasValue(1);
    }

    @Test
    void differentKeyPrefixesDoNotShareEntries() {
        var ru = players(new PlayersLookup.Online(1), "test:ru:");
        var us = players(new PlayersLookup.Online(1), "test:us:");

        ru.get(appId);
        ru.get(appId);
        us.get(appId);

        assertThat(calls).hasValue(2);
    }

    @Test
    void worksWithPriceCodec() {
        PriceLookup priced = new PriceLookup.Priced(new Price(100, 50, 50, "RUB"));
        Source<Integer, PriceLookup> delegate = id -> {
            calls.incrementAndGet();
            return priced;
        };
        var source = new CachingSource<>(delegate, cache, TTL, id -> "test:price:" + id, new PriceLookupCodec());

        source.get(appId);

        assertThat(source.get(appId)).isEqualTo(priced);
        assertThat(calls).hasValue(1);
    }
}
