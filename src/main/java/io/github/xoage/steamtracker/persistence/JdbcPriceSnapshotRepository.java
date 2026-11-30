package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceSnapshotRepository;
import java.time.Instant;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcPriceSnapshotRepository implements PriceSnapshotRepository {

    private final JdbcClient jdbc;

    JdbcPriceSnapshotRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(int appId, Instant ts, Price price) {
        jdbc.sql("""
                        INSERT INTO price_snapshot (app_id, ts, currency, initial_price, final_price, discount_pct)
                        VALUES (?, ?, ?, ?, ?, ?)
                        ON CONFLICT (app_id, ts) DO NOTHING
                        """)
                .params(appId, Timestamps.toDb(ts), price.currency(),
                        price.initial(), price.finalPrice(), price.discountPercent())
                .update();
    }
}