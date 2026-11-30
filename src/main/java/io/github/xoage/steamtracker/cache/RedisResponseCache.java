package io.github.xoage.steamtracker.cache;

import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
Cache-aside поверх Redis. Кэш вторичен: если Redis недоступен или запись повреждена,
значение берётся у источника, а приложение не падает.
 */
public class RedisResponseCache {

    private static final Logger log = LoggerFactory.getLogger(RedisResponseCache.class);

    private final StringRedisTemplate redis;

    public RedisResponseCache(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public <T> T getOrLoad(String key, Duration ttl, CacheCodec<T> codec, Supplier<T> loader) {
        return read(key, codec).orElseGet(() -> loadAndStore(key, ttl, codec, loader));
    }

    private <T> Optional<T> read(String key, CacheCodec<T> codec) {
        try {
            return Optional.ofNullable(redis.opsForValue().get(key))
                    .flatMap(raw -> decode(key, raw, codec));
        } catch (DataAccessException e) {
            log.warn("Redis недоступен при чтении кэша, ключ {}: {}", key, e.getMessage());
            return Optional.empty();
        }
    }

    /** Разбор строки не должен ронять вызов: любой сбой формата считаем промахом.*/
    private <T> Optional<T> decode(String key, String raw, CacheCodec<T> codec) {
        try {
            return Optional.of(codec.decode(raw));
        } catch (RuntimeException e) {
            log.warn("Повреждённая запись кэша, ключ {}: {}", key, raw);
            return Optional.empty();
        }
    }

    private <T> T loadAndStore(String key, Duration ttl, CacheCodec<T> codec, Supplier<T> loader) {
        T value = loader.get();
        store(key, ttl, codec.encode(value));
        return value;
    }

    private void store(String key, Duration ttl, String encoded) {
        try {
            redis.opsForValue().set(key, encoded, ttl);
        } catch (DataAccessException e) {
            log.warn("Redis недоступен при записи кэша, ключ {}: {}", key, e.getMessage());
        }
    }
}