package io.github.xoage.steamtracker.history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.catalog.AppCatalogService;
import io.github.xoage.steamtracker.domain.AppNotFoundException;
import io.github.xoage.steamtracker.domain.PlayersPoint;
import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeQueryRepository;
import io.github.xoage.steamtracker.support.InMemoryTrackedAppCatalog;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class HistoryServiceTest {

    private static final Instant TS = Instant.parse("2026-11-29T12:00:00Z");
    private static final SpikeEvent ANY_SPIKE = new SpikeEvent(730, "players", TS, 10, 5, 1, 5);
    private static final SpikeEvent OTHER_SPIKE = new SpikeEvent(570, "players", TS, 10, 5, 1, 5);

    private final AppCatalogService catalog = new AppCatalogService(new InMemoryTrackedAppCatalog());

    private final SpikeQueryRepository spikes = new SpikeQueryRepository() {
        @Override
        public List<SpikeEvent> latest(int limit) {
            return List.of(ANY_SPIKE, OTHER_SPIKE);
        }

        @Override
        public List<SpikeEvent> latestForApp(int appId, int limit) {
            return List.of(OTHER_SPIKE);
        }
    };

    private final HistoryService service = new HistoryService(catalog,
            (appId, limit) -> List.of(new PlayersPoint(TS, appId + limit)),
            (appId, limit) -> List.of(),
            spikes);

    @Test
    void playersOfTrackedAppAreReturned() {
        catalog.track(730, "CS2");

        assertThat(service.players(730, 5)).containsExactly(new PlayersPoint(TS, 735));
    }

    @Test
    void playersOfUnknownAppFail() {
        assertThatThrownBy(() -> service.players(1, 5)).isInstanceOf(AppNotFoundException.class);
    }

    @Test
    void pricesOfUnknownAppFail() {
        assertThatThrownBy(() -> service.prices(1, 5)).isInstanceOf(AppNotFoundException.class);
    }

    @Test
    void pricesOfTrackedAppWithoutSnapshotsAreEmpty() {
        catalog.track(730, "CS2");

        assertThat(service.prices(730, 5)).isEmpty();
    }

    @Test
    void spikesWithoutFilterReturnAll() {
        assertThat(service.spikes(null, 10)).containsExactly(ANY_SPIKE, OTHER_SPIKE);
    }

    @Test
    void spikesWithFilterReturnOnlyThatApp() {
        assertThat(service.spikes(570, 10)).containsExactly(OTHER_SPIKE);
    }
}