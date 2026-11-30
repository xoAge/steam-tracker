package io.github.xoage.steamtracker.ratelimit;

import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSource;
import io.github.xoage.steamtracker.domain.RateLimiter;

/** Декоратор: пускает запрос к источнику цен, только если лимит позволяет. */
public class RateLimitedPriceSource implements PriceSource {

    private final PriceSource delegate;
    private final RateLimiter limiter;

    public RateLimitedPriceSource(PriceSource delegate, RateLimiter limiter) {
        this.delegate = delegate;
        this.limiter = limiter;
    }

    @Override
    public PriceLookup currentPrice(int appId) {
        return limiter.execute(() -> delegate.currentPrice(appId));
    }
}