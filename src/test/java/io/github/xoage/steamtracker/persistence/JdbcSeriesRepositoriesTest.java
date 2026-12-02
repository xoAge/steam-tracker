package io.github.xoage.steamtracker.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.IntegrationTest;
import io.github.xoage.steamtracker.domain.PlayersPoint;
import io.github.xoage.steamtracker.domain.PlayersSeriesRepository;
import io.github.xoage.steamtracker.domain.PlayersSnapshotRepository;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PricePoint;
import io.github.xoage.steamtracker.domain.PriceSeriesRepository;
import io.github.xoage.steamtracker.domain.PriceSnapshotRepository;
import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeQueryRepository;
import io.github.xoage.steamtracker.domain.SpikeRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class JdbcSeriesRepositoriesTest {

    private static final int APP_ID = 900_006;
    private static final int OTHER_APP_ID = 900_007;
    private static final Instant T1 = Instant.parse("2026-11-29T10:00:00Z");
    private static final Instant T2 = Instant.parse("2026-11-29T11:00:00Z");
    private static final Instant T3 = Instant.parse("2026-11-29T12:00:00Z");

    @Autowired
    JdbcClient jdbc;
    @Autowired
    PlayersSnapshotRepository playersWriter;
    @Autowired
    PlayersSeriesRepository playersReader;
    @Autowired
    PriceSnapshotRepository priceWriter;
    @Autowired
    PriceSeriesRepository priceReader;
    @Autowired
    SpikeRepository spikeWriter;
    @Autowired
    SpikeQueryRepository spikeReader;

    @BeforeEach
    void insertApps() {
        jdbc.sql("INSERT INTO tracked_app (app_id, name) VALUES (?, 'Test 1'), (?, 'Test 2')")
                .params(APP_ID, OTHER_APP_ID)
                .update();
    }

    @Test
    void playersAreNewestFirstAndLimited() {
        playersWriter.save(APP_ID, T1, 10);
        playersWriter.save(APP_ID, T2, 20);
        playersWriter.save(APP_ID, T3, 30);

        assertThat(playersReader.latest(APP_ID, 2))
                .containsExactly(new PlayersPoint(T3, 30), new PlayersPoint(T2, 20));
    }

    @Test
    void playersOfOtherAppAreNotMixedIn() {
        playersWriter.save(OTHER_APP_ID, T1, 99);

        assertThat(playersReader.latest(APP_ID, 10)).isEmpty();
    }

    @Test
    void pricesAreNewestFirst() {
        priceWriter.save(APP_ID, T1, new Price(1000, 1000, 0, "RUB"));
        priceWriter.save(APP_ID, T2, new Price(1000, 500, 50, "RUB"));

        assertThat(priceReader.latest(APP_ID, 10)).containsExactly(
                new PricePoint(T2, new Price(1000, 500, 50, "RUB")),
                new PricePoint(T1, new Price(1000, 1000, 0, "RUB")));
    }

    @Test
    void spikesAreNewestFirstAndCanBeFiltered() {
        SpikeEvent older = new SpikeEvent(APP_ID, "players", T1, 5000, 1000, 50, 80);
        SpikeEvent newer = new SpikeEvent(OTHER_APP_ID, "players", T2, 6000, 1000, 50, 100);
        spikeWriter.save(older);
        spikeWriter.save(newer);

        assertThat(spikeReader.latest(1000)).containsSubsequence(newer, older);
        assertThat(spikeReader.latestForApp(APP_ID, 10)).containsExactly(older);
    }
}
