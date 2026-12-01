package io.github.xoage.steamtracker.notification;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.support.RedisTestSupport;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;

class RedisCooldownTest {

    private static final Duration TTL = Duration.ofMinutes(1);

    private final StringRedisTemplate redis = RedisTestSupport.newTemplate();
    private final RedisCooldown cooldown = new RedisCooldown(redis);
    private final String key = "test:cooldown:" + UUID.randomUUID();

    @Test
    void firstAcquireWinsSecondIsRejected() {
        assertThat(cooldown.tryAcquire(key, TTL)).isTrue();
        assertThat(cooldown.tryAcquire(key, TTL)).isFalse();
    }

    @Test
    void keyHasExpiration() {
        cooldown.tryAcquire(key, TTL);

        assertThat(redis.getExpire(key, TimeUnit.SECONDS)).isBetween(1L, 60L);
    }

    @Test
    void releaseAllowsAcquireAgain() {
        cooldown.tryAcquire(key, TTL);
        cooldown.release(key);

        assertThat(cooldown.tryAcquire(key, TTL)).isTrue();
    }

    @Test
    void redisDownMeansNotAcquired() {
        var dead = new RedisCooldown(RedisTestSupport.deadTemplate());

        assertThat(dead.tryAcquire(key, TTL)).isFalse();
    }
}
