package io.github.xoage.steamtracker.domain;

import java.time.Instant;

/** Наблюдатель узнаёт о каждом сохранённом снимке онлайна.*/
@FunctionalInterface
public interface PlayersObserver {

    void onPlayersCollected(TrackedApp app, Instant ts, int players);
}