package io.github.xoage.steamtracker.cache;

import io.github.xoage.steamtracker.domain.Source;
import java.time.Duration;
import java.util.function.Function;

/** Декоратор: кеширует результаты источника в Redis.*/
public class CachingSource<K, V> implements Source<K, V> {

    private final Source<K, V> delegate;
    private final RedisResponseCache cache;
    private final Duration ttl;
    private final Function<K, String> keyFor;
    private final CacheCodec<V> codec;

    public CachingSource(Source<K, V> delegate, RedisResponseCache cache, Duration ttl,
                         Function<K, String> keyFor, CacheCodec<V> codec) {
        this.delegate = delegate;
        this.cache = cache;
        this.ttl = ttl;
        this.keyFor = keyFor;
        this.codec = codec;
    }

    @Override
    public V get(K key) {
        return cache.getOrLoad(keyFor.apply(key), ttl, codec, () -> delegate.get(key));
    }
}
