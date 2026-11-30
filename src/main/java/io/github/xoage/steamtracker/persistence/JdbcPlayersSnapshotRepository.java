package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.PlayersSnapshotRepository;
import java.time.Instant;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcPlayersSnapshotRepository implements PlayersSnapshotRepository {

    private final JdbcClient jdbc;

    JdbcPlayersSnapshotRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(int appId, Instant ts, int players) {
        jdbc.sql("""
                        INSERT INTO players_snapshot (app_id, ts, players)
                        VALUES (?, ?, ?)
                        ON CONFLICT (app_id, ts) DO NOTHING
                        """)
                .params(appId, Timestamps.toDb(ts), players)
                .update();
    }
}
