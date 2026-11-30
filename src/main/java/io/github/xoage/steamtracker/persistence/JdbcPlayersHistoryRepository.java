package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.PlayersHistoryRepository;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcPlayersHistoryRepository implements PlayersHistoryRepository {

    private final JdbcClient jdbc;

    JdbcPlayersHistoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Integer> sameHourOnPreviousDays(int appId, Instant ts, int days) {
        Instant dayStart = ts.truncatedTo(ChronoUnit.DAYS);
        int hour = ts.atOffset(ZoneOffset.UTC).getHour();
        return jdbc.sql("""
                        SELECT players FROM players_snapshot
                        WHERE app_id = ? AND ts >= ? AND ts < ?
                          AND EXTRACT(HOUR FROM ts AT TIME ZONE 'UTC') = ?
                        ORDER BY ts
                        """)
                .params(appId,
                        Timestamps.toDb(dayStart.minus(days, ChronoUnit.DAYS)),
                        Timestamps.toDb(dayStart),
                        hour)
                .query(Integer.class)
                .list();
    }
}