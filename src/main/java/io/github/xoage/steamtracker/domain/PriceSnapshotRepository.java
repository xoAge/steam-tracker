package io.github.xoage.steamtracker.domain;

import java.time.Instant;

/** запись снимков цен.*/
public interface PriceSnapshotRepository {

    /** Повторная запись игнорируется.*/
    void save(int appId, Instant ts, Price price);
}
