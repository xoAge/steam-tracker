package io.github.xoage.steamtracker.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.IntegrationTest;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceHistoryRepository;
import io.github.xoage.steamtracker.domain.PriceSnapshotRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class JdbcPriceHistoryRepositoryTest {

    private static final int APP_ID = 900_004;
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");

    @Autowired
    JdbcClient jdbc;
    @Autowired
    PriceSnapshotRepository prices;
    @Autowired
    PriceHistoryRepository history;

    @BeforeEach
    void insertApp() {
        jdbc.sql("INSERT INTO tracked_app (app_id, name) VALUES (?, 'Тестовая игра')").param(APP_ID).update();
    }

    @Test
    void returnsDiscountOfLatestEarlierSnapshot() {
        prices.save(APP_ID, NOW.minusSeconds(7200), new Price(1000, 1000, 0, "RUB"));
        prices.save(APP_ID, NOW.minusSeconds(3600), new Price(1000, 500, 50, "RUB"));

        assertThat(history.previousDiscountPercent(APP_ID, NOW)).contains(50);
    }

    @Test
    void ignoresSnapshotAtTheSameMomentAndLater() {
        prices.save(APP_ID, NOW, new Price(1000, 500, 50, "RUB"));
        prices.save(APP_ID, NOW.plusSeconds(60), new Price(1000, 300, 70, "RUB"));

        assertThat(history.previousDiscountPercent(APP_ID, NOW)).isEmpty();
    }

    @Test
    void isEmptyForGameWithoutSnapshots() {
        assertThat(history.previousDiscountPercent(APP_ID, NOW)).isEmpty();
    }
}