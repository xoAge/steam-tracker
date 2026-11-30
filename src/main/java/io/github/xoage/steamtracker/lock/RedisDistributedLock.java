package io.github.xoage.steamtracker.lock;

import io.github.xoage.steamtracker.domain.DistributedLock;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

/** Блокировка на Redis: SET NX PX для захвата и Lua со сверкой токена для освобождения. */
@Component
public class RedisDistributedLock implements DistributedLock {

    private static final Logger log = LoggerFactory.getLogger(RedisDistributedLock.class);

    private static final DefaultRedisScript<Long> RELEASE = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    private final StringRedisTemplate redis;

    public RedisDistributedLock(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public <T> Optional<T> tryRun(String key, Duration lease, Supplier<T> action) {
        String token = UUID.randomUUID().toString();
        return acquire(key, token, lease)
                ? Optional.of(runAndRelease(key, token, action))
                : Optional.empty();
    }

    private boolean acquire(String key, String token, Duration lease) {
        try {
            return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(key, token, lease));
        } catch (DataAccessException e) {
            log.warn("Redis недоступен, блокировку {} взять не удалось: {}", key, e.getMessage());
            return false;
        }
    }

    private <T> T runAndRelease(String key, String token, Supplier<T> action) {
        try {
            return action.get();
        } finally {
            release(key, token);
        }
    }

    private void release(String key, String token) {
        try {
            redis.execute(RELEASE, List.of(key), token);
        } catch (DataAccessException e) {
            log.warn("Не удалось снять блокировку {}, она истечёт сама: {}", key, e.getMessage());
        }
    }
}