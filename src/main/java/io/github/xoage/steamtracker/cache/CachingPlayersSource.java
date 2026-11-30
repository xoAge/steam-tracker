package io.github.xoage.steamtracker.cache;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSource;
import java.time.Duration;

/** Декоратор: кэширует онлайн игры в Redis. */
public class CachingPlayersSource implements PlayersSource {

    private static final PlayersLookupCodec CODEC = new PlayersLookupCodec();

    private final PlayersSource delegate;
    private final RedisResponseCache cache;
    private final Duration ttl;

    public CachingPlayersSource(PlayersSource delegate, RedisResponseCache cache, Duration ttl) {
        this.delegate = delegate;
        this.cache = cache;
        this.ttl = ttl;
    }

    @Override
    public PlayersLookup currentPlayers(int appId) {
        return cache.getOrLoad("steam:cache:players:" + appId, ttl, CODEC,
                () -> delegate.currentPlayers(appId));
    }
}