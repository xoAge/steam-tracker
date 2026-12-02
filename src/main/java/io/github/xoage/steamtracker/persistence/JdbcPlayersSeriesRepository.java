package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.PlayersPoint;
import io.github.xoage.steamtracker.domain.PlayersSeriesRepository;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcPlayersSeriesRepository implements PlayersSeriesRepository {

    private final JdbcClient jdbc;

    JdbcPlayersSeriesRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<PlayersPoint> latest(int appId, int limit) {
        return jdbc.sql("SELECT ts, players FROM players_snapshot WHERE app_id = ? ORDER BY ts DESC LIMIT ?")
                .params(appId, limit)
                .query((rs, rowNum) -> new PlayersPoint(Timestamps.fromDb(rs, "ts"), rs.getInt("players")))
                .list();
    }
}