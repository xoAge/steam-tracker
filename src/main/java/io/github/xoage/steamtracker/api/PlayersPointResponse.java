package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.domain.PlayersPoint;
import java.time.Instant;

/** DTO ответа онлайн в момент снимка.*/
public record PlayersPointResponse(Instant ts, int players) {

    static PlayersPointResponse from(PlayersPoint point) {
        return new PlayersPointResponse(point.ts(), point.players());
    }
}