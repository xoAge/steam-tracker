package io.github.xoage.steamtracker.persistence;

import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PricePoint;
import io.github.xoage.steamtracker.domain.PriceSeriesRepository;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class JdbcPriceSeriesRepository implements PriceSeriesRepository {

    private final JdbcClient jdbc;

    JdbcPriceSeriesRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<PricePoint> latest(int appId, int limit) {
        return jdbc.sql("""
                        SELECT ts, currency, initial_price, final_price, discount_pct
                        FROM price_snapshot
                        WHERE app_id = ?
                        ORDER BY ts DESC
                        LIMIT ?
                        """)
                .params(appId, limit)
                .query((rs, rowNum) -> new PricePoint(Timestamps.fromDb(rs, "ts"),
                        new Price(rs.getInt("initial_price"), rs.getInt("final_price"),
                                rs.getInt("discount_pct"), rs.getString("currency"))))
                .list();
    }
}
