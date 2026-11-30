package io.github.xoage.steamtracker.resilience;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSource;

/** Декоратор: выполняет запрос цены под ретраи, breaker. */
public class GuardedPriceSource implements PriceSource {

    private final PriceSource delegate;
    private final CallGuard guard;

    public GuardedPriceSource(PriceSource delegate, CallGuard guard) {
        this.delegate = delegate;
        this.guard = guard;
    }

    @Override
    public PriceLookup currentPrice(int appId) {
        return guard.execute(() -> delegate.currentPrice(appId));
    }
}