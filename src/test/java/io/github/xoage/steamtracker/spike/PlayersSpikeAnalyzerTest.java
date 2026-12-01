package io.github.xoage.steamtracker.spike;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.PlayersHistoryRepository;
import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class PlayersSpikeAnalyzerTest {

    private static final TrackedApp APP = new TrackedApp(730, "CS2");
    private static final Instant TS = Instant.parse("2026-11-29T12:30:00Z");
    private static final SpikeProperties PROPS = new SpikeProperties(3.0, 3, 0.0, 0.0, 7);

    private final List<Alert> alerts = new ArrayList<>();
    private final List<SpikeEvent> saved = new ArrayList<>();

    private PlayersSpikeAnalyzer analyzer(PlayersHistoryRepository history) {
        return new PlayersSpikeAnalyzer(history, saved::add, new SpikeDetector(PROPS.settings()), PROPS, alerts::add);
    }

    @Test
    void savesEventOnSpike() {
        analyzer((appId, ts, days) -> List.of(8, 10, 12)).onPlayersCollected(APP, TS, 16);

        assertThat(saved).containsExactly(new SpikeEvent(730, "players", TS, 16, 10, 2, 3));
    }

    @Test
    void savesNothingWhenNormal() {
        analyzer((appId, ts, days) -> List.of(8, 10, 12)).onPlayersCollected(APP, TS, 11);

        assertThat(saved).isEmpty();
    }

    @Test
    void savesNothingWhenNotEnoughHistory() {
        analyzer((appId, ts, days) -> List.of(8)).onPlayersCollected(APP, TS, 1_000_000);

        assertThat(saved).isEmpty();
    }

    @Test
    void asksHistoryForTheSameGameTimeAndConfiguredDays() {
        AtomicReference<String> request = new AtomicReference<>();

        analyzer((appId, ts, days) -> {
            request.set(appId + "/" + ts + "/" + days);
            return List.of();
        }).onPlayersCollected(APP, TS, 5);

        assertThat(request.get()).isEqualTo("730/2026-11-29T12:30:00Z/7");
    }

    @Test
    void publishesAlertOnSpike() {
        analyzer((appId, ts, days) -> List.of(8, 10, 12)).onPlayersCollected(APP, TS, 16);

        assertThat(alerts).containsExactly(new Alert.SpikeDetected(APP, 16, 10, 3));
    }

    @Test
    void publishesNothingWhenNormal() {
        analyzer((appId, ts, days) -> List.of(8, 10, 12)).onPlayersCollected(APP, TS, 11);

        assertThat(alerts).isEmpty();
    }

}