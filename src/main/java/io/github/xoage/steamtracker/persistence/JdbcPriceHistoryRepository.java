package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.PriceHistoryRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcPriceHistoryRepository implements PriceHistoryRepository {

    private final JdbcClient jdbc;

    JdbcPriceHistoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Integer> previousDiscountPercent(int appId, Instant before) {
        return jdbc.sql("""
                        SELECT discount_pct FROM price_snapshot
                        WHERE app_id = ? AND ts < ?
                        ORDER BY ts DESC
                        LIMIT 1
                        """)
                .params(appId, Timestamps.toDb(before))
                .query(Integer.class)
                .optional();
    }
}