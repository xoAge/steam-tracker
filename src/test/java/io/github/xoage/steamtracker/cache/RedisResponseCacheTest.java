package io.github.xoage.steamtracker.cache;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.support.RedisTestSupport;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;

class RedisResponseCacheTest {

    private static final Duration TTL = Duration.ofMinutes(1);
    private static final PlayersLookupCodec CODEC = new PlayersLookupCodec();

    private final StringRedisTemplate redis = RedisTestSupport.newTemplate();
    private final RedisResponseCache cache = new RedisResponseCache(redis);
    private final AtomicInteger loads = new AtomicInteger();

    private PlayersLookup load() {
        loads.incrementAndGet();
        return new PlayersLookup.Online(42);
    }

    private static String uniqueKey() {
        return "test:cache:" + UUID.randomUUID();
    }

    @Test
    void loadsOnMissAndServesFromCacheOnHit() {
        String key = uniqueKey();

        PlayersLookup first = cache.getOrLoad(key, TTL, CODEC, this::load);
        PlayersLookup second = cache.getOrLoad(key, TTL, CODEC, this::load);

        assertThat(first).isEqualTo(second).isEqualTo(new PlayersLookup.Online(42));
        assertThat(loads).hasValue(1);
    }

    @Test
    void storedValueExpires() {
        String key = uniqueKey();

        cache.getOrLoad(key, TTL, CODEC, this::load);

        assertThat(redis.getExpire(key, TimeUnit.SECONDS)).isBetween(1L, 60L);
    }

    @Test
    void treatsCorruptedValueAsMissAndRewritesIt() {
        String key = uniqueKey();
        redis.opsForValue().set(key, "мусор");

        PlayersLookup value = cache.getOrLoad(key, TTL, CODEC, this::load);

        assertThat(value).isEqualTo(new PlayersLookup.Online(42));
        assertThat(redis.opsForValue().get(key)).isEqualTo("ONLINE:42");
    }

    @Test
    void worksWithoutRedis() {
        var deadCache = new RedisResponseCache(RedisTestSupport.deadTemplate());

        PlayersLookup value = deadCache.getOrLoad(uniqueKey(), TTL, CODEC, this::load);

        assertThat(value).isEqualTo(new PlayersLookup.Online(42));
    }
}