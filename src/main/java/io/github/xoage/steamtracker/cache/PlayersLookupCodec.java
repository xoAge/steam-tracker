package io.github.xoage.steamtracker.cache;

import io.github.xoage.steamtracker.domain.PlayersLookup;

/** Формат: ONLINE:{игроки} или UNKNOWN.*/
public class PlayersLookupCodec implements CacheCodec<PlayersLookup> {

    private static final String ONLINE = "ONLINE";
    private static final String UNKNOWN = "UNKNOWN";

    @Override
    public String encode(PlayersLookup value) {
        return switch (value) {
            case PlayersLookup.Online(int players) -> ONLINE + ":" + players;
            case PlayersLookup.UnknownApp unknown -> UNKNOWN;
        };
    }

    @Override
    public PlayersLookup decode(String raw) {
        String[] parts = raw.split(":");
        return switch (parts[0]) {
            case ONLINE -> new PlayersLookup.Online(Integer.parseInt(parts[1]));
            case UNKNOWN -> new PlayersLookup.UnknownApp();
            default -> throw new IllegalArgumentException("Неизвестный формат кэша: " + raw);
        };
    }
}