package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.TrackedApp;
import io.github.xoage.steamtracker.domain.TrackedAppRepository;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcTrackedAppRepository implements TrackedAppRepository {

    private final JdbcClient jdbc;

    JdbcTrackedAppRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<TrackedApp> findEnabled() {
        return jdbc.sql("SELECT app_id, name FROM tracked_app WHERE enabled ORDER BY app_id")
                .query((rs, rowNum) -> new TrackedApp(rs.getInt("app_id"), rs.getString("name")))
                .list();
    }
}
