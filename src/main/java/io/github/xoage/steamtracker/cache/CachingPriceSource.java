package io.github.xoage.steamtracker.cache;

import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSource;
import java.time.Duration;

/** Декоратор: кэширует цены в Redis. Регион входит в ключ, у каждого региона своя цена. */
public class CachingPriceSource implements PriceSource {

    private static final PriceLookupCodec CODEC = new PriceLookupCodec();

    private final PriceSource delegate;
    private final RedisResponseCache cache;
    private final Duration ttl;
    private final String countryCode;

    public CachingPriceSource(PriceSource delegate, RedisResponseCache cache, Duration ttl, String countryCode) {
        this.delegate = delegate;
        this.cache = cache;
        this.ttl = ttl;
        this.countryCode = countryCode;
    }

    @Override
    public PriceLookup currentPrice(int appId) {
        return cache.getOrLoad("steam:cache:price:" + countryCode + ":" + appId, ttl, CODEC,
                () -> delegate.currentPrice(appId));
    }
}