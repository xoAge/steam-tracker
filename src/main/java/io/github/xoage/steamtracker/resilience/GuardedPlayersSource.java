package io.github.xoage.steamtracker.resilience;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSource;

/** Декоратор: выполняет запрос онлайна под ретраи, breaker.*/
public class GuardedPlayersSource implements PlayersSource {

    private final PlayersSource delegate;
    private final CallGuard guard;

    public GuardedPlayersSource(PlayersSource delegate, CallGuard guard) {
        this.delegate = delegate;
        this.guard = guard;
    }

    @Override
    public PlayersLookup currentPlayers(int appId) {
        return guard.execute(() -> delegate.currentPlayers(appId));
    }
}