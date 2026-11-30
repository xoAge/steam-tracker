package io.github.xoage.steamtracker.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.IntegrationTest;
import io.github.xoage.steamtracker.domain.PlayersSnapshotRepository;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceSnapshotRepository;
import io.github.xoage.steamtracker.domain.TrackedApp;
import io.github.xoage.steamtracker.domain.TrackedAppRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class JdbcRepositoriesTest {

    private static final int APP_ID = 900_002;
    private static final Instant TS = Instant.parse("2026-11-29T12:00:00Z");

    @Autowired
    JdbcClient jdbc;
    @Autowired
    TrackedAppRepository apps;
    @Autowired
    PlayersSnapshotRepository players;
    @Autowired
    PriceSnapshotRepository prices;

    @BeforeEach
    void insertApp() {
        jdbc.sql("INSERT INTO tracked_app (app_id, name, enabled) VALUES (?, 'Тестовая игра', TRUE)")
                .param(APP_ID)
                .update();
    }

    @Test
    void findEnabledReturnsDemoAndNewApps() {
        assertThat(apps.findEnabled())
                .extracting(TrackedApp::appId)
                .contains(730, 1245620, APP_ID);
    }

    @Test
    void findEnabledSkipsDisabledApps() {
        jdbc.sql("UPDATE tracked_app SET enabled = FALSE WHERE app_id = ?").param(APP_ID).update();

        assertThat(apps.findEnabled()).extracting(TrackedApp::appId).doesNotContain(APP_ID);
    }

    @Test
    void savesPlayers() {
        players.save(APP_ID, TS, 1234);

        assertThat(playersOf(APP_ID)).containsExactly(1234);
    }

    @Test
    void ignoresDuplicatePlayersSnapshot() {
        players.save(APP_ID, TS, 1234);
        players.save(APP_ID, TS, 9999);

        assertThat(playersOf(APP_ID)).containsExactly(1234);
    }

    @Test
    void savesPrice() {
        prices.save(APP_ID, TS, new Price(359900, 179950, 50, "RUB"));

        assertThat(jdbc.sql("SELECT final_price FROM price_snapshot WHERE app_id = ?")
                .param(APP_ID).query(Integer.class).single()).isEqualTo(179950);
    }

    @Test
    void ignoresDuplicatePriceSnapshot() {
        prices.save(APP_ID, TS, new Price(100, 100, 0, "RUB"));
        prices.save(APP_ID, TS, new Price(100, 50, 50, "RUB"));

        assertThat(jdbc.sql("SELECT count(*) FROM price_snapshot WHERE app_id = ?")
                .param(APP_ID).query(Long.class).single()).isEqualTo(1L);
    }

    @Test
    void rejectsSnapshotForUnknownApp() {
        assertThatThrownBy(() -> players.save(999_999_999, TS, 1))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private java.util.List<Integer> playersOf(int appId) {
        return jdbc.sql("SELECT players FROM players_snapshot WHERE app_id = ?")
                .param(appId).query(Integer.class).list();
    }
}