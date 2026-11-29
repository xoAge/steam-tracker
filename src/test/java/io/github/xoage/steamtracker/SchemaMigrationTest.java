package io.github.xoage.steamtracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class SchemaMigrationTest {

    private static final int APP_ID = 730;
    private static final OffsetDateTime TS = OffsetDateTime.parse("2026-11-29T12:00:00Z");

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void insertApp() {
        jdbc.sql("INSERT INTO tracked_app (app_id, name) VALUES (?, ?)")
                .params(APP_ID, "Counter-Strike 2")
                .update();
    }

    @Test
    void storesPlayersSnapshot() {
        insertPlayers(APP_ID, 1_000_000);

        Integer players = jdbc.sql("SELECT players FROM players_snapshot WHERE app_id = ?")
                .param(APP_ID)
                .query(Integer.class)
                .single();

        assertThat(players).isEqualTo(1_000_000);
    }

    @Test
    void rejectsDuplicateTimestampForSameApp() {
        insertPlayers(APP_ID, 10);

        assertThatThrownBy(() -> insertPlayers(APP_ID, 20))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsNegativePlayers() {
        assertThatThrownBy(() -> insertPlayers(APP_ID, -1))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsSnapshotForUnknownApp() {
        assertThatThrownBy(() -> insertPlayers(999, 5))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsFinalPriceAboveInitial() {
        assertThatThrownBy(() -> insertPrice(1000, 1500, 0))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsDiscountOutOfRange() {
        assertThatThrownBy(() -> insertPrice(1000, 500, 150))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void storesPriceSnapshot() {
        insertPrice(100_000, 50_000, 50);

        Integer discount = jdbc.sql("SELECT discount_pct FROM price_snapshot WHERE app_id = ?")
                .param(APP_ID)
                .query(Integer.class)
                .single();

        assertThat(discount).isEqualTo(50);
    }

    private void insertPlayers(int appId, int players) {
        jdbc.sql("INSERT INTO players_snapshot (app_id, ts, players) VALUES (?, ?, ?)")
                .params(appId, TS, players)
                .update();
    }

    private void insertPrice(int initial, int fin, int discount) {
        jdbc.sql("""
                INSERT INTO price_snapshot (app_id, ts, currency, initial_price, final_price, discount_pct)
                VALUES (?, ?, 'RUB', ?, ?, ?)
                """)
                .params(APP_ID, TS, initial, fin, discount)
                .update();
    }
}

