package io.github.xoage.steamtracker.domain;

import java.time.Instant;
import java.util.List;

/** история онлайна для сравнения.*/
public interface PlayersHistoryRepository {

    List<Integer> sameHourOnPreviousDays(int appId, Instant ts, int days);
}