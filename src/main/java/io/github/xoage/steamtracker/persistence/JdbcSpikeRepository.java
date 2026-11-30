package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcSpikeRepository implements SpikeRepository {

    private final JdbcClient jdbc;

    JdbcSpikeRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(SpikeEvent event) {
        jdbc.sql("""
                        INSERT INTO spike_event (app_id, metric, ts, value, mean, std, z_score)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (app_id, metric, ts) DO NOTHING
                        """)
                .params(event.appId(), event.metric(), Timestamps.toDb(event.ts()),
                        event.value(), event.mean(), event.std(), event.zScore())
                .update();
    }
}