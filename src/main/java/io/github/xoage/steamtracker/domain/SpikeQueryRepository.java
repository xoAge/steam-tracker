package io.github.xoage.steamtracker.domain;

import java.util.List;

/** Порт: чтение найденных всплесков для API.*/
public interface SpikeQueryRepository {

    List<SpikeEvent> latest(int limit);

    List<SpikeEvent> latestForApp(int appId, int limit);
}
