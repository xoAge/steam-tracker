package io.github.xoage.steamtracker.domain;

import java.time.Instant;

/** запись снимков онлайна.*/
public interface PlayersSnapshotRepository {

    /** Повторная запись игнорируется.*/
    void save(int appId, Instant ts, int players);
}