package io.github.xoage.steamtracker.notification;

import io.github.xoage.steamtracker.domain.Cooldown;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisCooldown implements Cooldown {

    private static final Logger log = LoggerFactory.getLogger(RedisCooldown.class);

    private final StringRedisTemplate redis;

    public RedisCooldown(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public boolean tryAcquire(String key, Duration ttl) {
        try {
            return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(key, "1", ttl));
        } catch (DataAccessException e) {
            log.warn("Redis недоступен, cooldown {} взять не удалось: {}", key, e.getMessage());
            return false;
        }
    }

    @Override
    public void release(String key) {
        try {
            redis.delete(key);
        } catch (DataAccessException e) {
            log.warn("Не удалось снять cooldown {}, он истечёт сам: {}", key, e.getMessage());
        }
    }
}