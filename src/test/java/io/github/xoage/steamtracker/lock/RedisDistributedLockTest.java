package io.github.xoage.steamtracker.lock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.support.RedisTestSupport;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;

class RedisDistributedLockTest {

    private static final Duration LEASE = Duration.ofMinutes(1);

    private final StringRedisTemplate redis = RedisTestSupport.newTemplate();
    private final RedisDistributedLock lock = new RedisDistributedLock(redis);
    private final String key = "test:lock:" + UUID.randomUUID();

    @Test
    void runsActionAndReturnsResult() {
        assertThat(lock.tryRun(key, LEASE, () -> "done")).contains("done");
    }

    @Test
    void secondCallIsRejectedWhileHeld() {
        Optional<Optional<String>> outer = lock.tryRun(key, LEASE, () -> lock.tryRun(key, LEASE, () -> "inner"));

        assertThat(outer).contains(Optional.empty());
    }

    @Test
    void setsExpirationOnKey() {
        Optional<Long> ttl = lock.tryRun(key, LEASE, () -> redis.getExpire(key, TimeUnit.MILLISECONDS));

        assertThat(ttl).get().satisfies(ms -> assertThat(ms).isPositive());
    }

    @Test
    void releasesAfterRun() {
        lock.tryRun(key, LEASE, () -> "first");

        assertThat(redis.hasKey(key)).isFalse();
        assertThat(lock.tryRun(key, LEASE, () -> "second")).contains("second");
    }

    @Test
    void releasesWhenActionThrows() {
        assertThatThrownBy(() -> lock.tryRun(key, LEASE, () -> {
            throw new IllegalStateException("сбой");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(redis.hasKey(key)).isFalse();
    }

    @Test
    void doesNotReleaseForeignLock() {
        lock.tryRun(key, LEASE, () -> {
            redis.opsForValue().set(key, "чужой-токен");
            return "done";
        });

        assertThat(redis.opsForValue().get(key)).isEqualTo("чужой-токен");
    }

    @Test
    void returnsEmptyWhenRedisIsDown() {
        var deadLock = new RedisDistributedLock(RedisTestSupport.deadTemplate());

        assertThat(deadLock.tryRun(key, LEASE, () -> "done")).isEmpty();
    }
}