package io.github.xoage.steamtracker.ratelimit;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSource;
import io.github.xoage.steamtracker.domain.RateLimiter;

/** Декоратор: пускает запрос к источнику онлайна, только если лимит позволяет.*/
public class RateLimitedPlayersSource implements PlayersSource {

    private final PlayersSource delegate;
    private final RateLimiter limiter;

    public RateLimitedPlayersSource(PlayersSource delegate, RateLimiter limiter) {
        this.delegate = delegate;
        this.limiter = limiter;
    }

    @Override
    public PlayersLookup currentPlayers(int appId) {
        return limiter.execute(() -> delegate.currentPlayers(appId));
    }
}