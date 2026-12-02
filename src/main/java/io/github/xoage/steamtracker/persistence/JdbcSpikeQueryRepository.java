package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeQueryRepository;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcSpikeQueryRepository implements SpikeQueryRepository {

    private static final String SELECT = "SELECT app_id, metric, ts, value, mean, std, z_score FROM spike_event ";
    private static final RowMapper<SpikeEvent> MAPPER = (rs, rowNum) -> new SpikeEvent(
            rs.getInt("app_id"), rs.getString("metric"), Timestamps.fromDb(rs, "ts"),
            rs.getDouble("value"), rs.getDouble("mean"), rs.getDouble("std"), rs.getDouble("z_score"));

    private final JdbcClient jdbc;

    JdbcSpikeQueryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<SpikeEvent> latest(int limit) {
        return jdbc.sql(SELECT + "ORDER BY ts DESC LIMIT ?")
                .param(limit)
                .query(MAPPER)
                .list();
    }

    @Override
    public List<SpikeEvent> latestForApp(int appId, int limit) {
        return jdbc.sql(SELECT + "WHERE app_id = ? ORDER BY ts DESC LIMIT ?")
                .params(appId, limit)
                .query(MAPPER)
                .list();
    }
}