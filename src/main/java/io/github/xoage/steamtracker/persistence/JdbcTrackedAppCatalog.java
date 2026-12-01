package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.TrackedAppCatalog;
import io.github.xoage.steamtracker.domain.TrackedAppInfo;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcTrackedAppCatalog implements TrackedAppCatalog {

    private static final String COLUMNS = "app_id, name, enabled";
    private static final RowMapper<TrackedAppInfo> MAPPER = (rs, rowNum) ->
            new TrackedAppInfo(rs.getInt("app_id"), rs.getString("name"), rs.getBoolean("enabled"));

    private final JdbcClient jdbc;

    JdbcTrackedAppCatalog(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public TrackedAppInfo track(int appId, String name) {
        return jdbc.sql("""
                        INSERT INTO tracked_app (app_id, name) VALUES (?, ?)
                        ON CONFLICT (app_id) DO UPDATE SET name = EXCLUDED.name, enabled = TRUE
                        RETURNING""" + " " + COLUMNS)
                .params(appId, name)
                .query(MAPPER)
                .single();
    }

    @Override
    public List<TrackedAppInfo> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM tracked_app ORDER BY app_id")
                .query(MAPPER)
                .list();
    }

    @Override
    public Optional<TrackedAppInfo> findById(int appId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM tracked_app WHERE app_id = ?")
                .param(appId)
                .query(MAPPER)
                .optional();
    }

    @Override
    public Optional<TrackedAppInfo> disable(int appId) {
        return jdbc.sql("UPDATE tracked_app SET enabled = FALSE WHERE app_id = ? RETURNING " + COLUMNS)
                .param(appId)
                .query(MAPPER)
                .optional();
    }
}
