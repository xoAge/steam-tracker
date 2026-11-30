package io.github.xoage.steamtracker.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.IntegrationTest;
import io.github.xoage.steamtracker.domain.PlayersHistoryRepository;
import io.github.xoage.steamtracker.domain.PlayersSnapshotRepository;
import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class JdbcHistoryAndSpikeRepositoryTest {

    private static final int APP_ID = 900_003;

    @Autowired
    JdbcClient jdbc;
    @Autowired
    PlayersSnapshotRepository players;
    @Autowired
    PlayersHistoryRepository history;
    @Autowired
    SpikeRepository spikes;

    @BeforeEach
    void insertApp() {
        jdbc.sql("INSERT INTO tracked_app (app_id, name) VALUES (?, 'Тестовая игра')").param(APP_ID).update();
    }

    @Test
    void historyContainsOnlySameHourOfPreviousDays() {
        players.save(APP_ID, Instant.parse("2026-11-28T12:05:00Z"), 100);
        players.save(APP_ID, Instant.parse("2026-11-27T12:55:00Z"), 200);
        players.save(APP_ID, Instant.parse("2026-11-28T13:05:00Z"), 300);
        players.save(APP_ID, Instant.parse("2026-11-29T12:00:00Z"), 400);
        players.save(APP_ID, Instant.parse("2026-11-19T12:05:00Z"), 500);

        assertThat(history.sameHourOnPreviousDays(APP_ID, Instant.parse("2026-11-29T12:30:00Z"), 7))
                .containsExactly(200, 100);
    }

    @Test
    void historyIsEmptyForGameWithoutSnapshots() {
        assertThat(history.sameHourOnPreviousDays(APP_ID, Instant.parse("2026-11-29T12:30:00Z"), 7)).isEmpty();
    }

    @Test
    void savesSpikeEvent() {
        spikes.save(spike());

        assertThat(count()).isEqualTo(1L);
    }

    @Test
    void ignoresDuplicateSpikeEvent() {
        spikes.save(spike());
        spikes.save(spike());

        assertThat(count()).isEqualTo(1L);
    }

    private static SpikeEvent spike() {
        return new SpikeEvent(APP_ID, "players", Instant.parse("2026-11-29T12:30:00Z"), 5000, 1000, 50, 80);
    }

    private long count() {
        return jdbc.sql("SELECT count(*) FROM spike_event WHERE app_id = ?")
                .param(APP_ID).query(Long.class).single();
    }
}